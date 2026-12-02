package com.gabrielpelincel.attd_project.modules.agentes.service;

import com.gabrielpelincel.attd_project.modules.agentes.domain.FerramentaAgente;
import com.gabrielpelincel.attd_project.modules.agentes.domain.SessaoOrientacaoAgente;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SessaoOrientacaoAgenteResponseDTO;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SolicitarOrientacaoAgenteRequestDTO;
import com.gabrielpelincel.attd_project.modules.agentes.port.OrquestradorAgenteIaPort;
import com.gabrielpelincel.attd_project.modules.agentes.repository.SessaoOrientacaoAgenteRepository;
import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class AgenteOrientacaoService {

    private final SessaoOrientacaoAgenteRepository sessaoRepository;
    private final ColaboradorPort colaboradorPort;
    private final CursoCatalogoPort cursoCatalogoPort;
    private final PoliticaSegurancaAgenteService politicaSeguranca;
    private final OrquestradorAgenteIaPort orquestradorAgentePort;

    public AgenteOrientacaoService(SessaoOrientacaoAgenteRepository sessaoRepository,
                                   ColaboradorPort colaboradorPort,
                                   CursoCatalogoPort cursoCatalogoPort,
                                   PoliticaSegurancaAgenteService politicaSeguranca,
                                   OrquestradorAgenteIaPort orquestradorAgentePort) {
        this.sessaoRepository = sessaoRepository;
        this.colaboradorPort = colaboradorPort;
        this.cursoCatalogoPort = cursoCatalogoPort;
        this.politicaSeguranca = politicaSeguranca;
        this.orquestradorAgentePort = orquestradorAgentePort;
    }

    @Transactional
    public SessaoOrientacaoAgenteResponseDTO solicitarOrientacao(SolicitarOrientacaoAgenteRequestDTO request) {
        if (request == null || request.getColaboradorId() == null) {
            throw new IllegalArgumentException("O ID do colaborador é obrigatório para coordenação por agentes.");
        }

        ColaboradorPort.ColaboradorResumo colaborador = colaboradorPort.buscarResumoPorId(request.getColaboradorId());

        // 1. Governança RF04 / RNF03: exigir autorização explícita do colaborador
        politicaSeguranca.exigirAutorizacaoDoUsuario(colaborador, request.getAutorizacaoConfirmada());
        if (Boolean.TRUE.equals(request.getAutorizacaoConfirmada()) && !colaborador.autorizacaoAgenteIa()) {
            colaboradorPort.atualizarAutorizacaoAgenteIa(colaborador.id(), true);
        }

        // 2. Governança RNF03: validar escopo de ferramentas contra allowlist
        List<String> ferramentasAutorizadas = politicaSeguranca.validarEscopoFerramentas(
                request.getFerramentasSolicitadas()
        );

        // 3. Governança RNF03: mascarar dados pessoais (PII) e restringir acesso a informações apenas permitidas
        PoliticaSegurancaAgenteService.ResultadoSanitizacao sanitizacao =
                politicaSeguranca.sanitizarTextoPii(request.getObjetivoOrientacao());

        int horasSemanais = (request.getDisponibilidadeSemanalHoras() != null
                && request.getDisponibilidadeSemanalHoras() > 0)
                ? request.getDisponibilidadeSemanalHoras()
                : 4;

        List<CursoCatalogoPort.CursoCatalogoItem> cursosVisiveis =
                ferramentasAutorizadas.contains(FerramentaAgente.CONSULTAR_CATALOGO_CURSOS.name())
                        ? cursoCatalogoPort.listarCursosAtivos()
                        : List.of();

        OrquestradorAgenteIaPort.ContextoAgenteSeguro contextoSeguro = new OrquestradorAgenteIaPort.ContextoAgenteSeguro(
                politicaSeguranca.gerarPseudonimoColaborador(colaborador.id()),
                colaborador.cargo(),
                colaborador.nivelCompetencia(),
                sanitizacao.textoSanitizado(),
                horasSemanais,
                ferramentasAutorizadas,
                cursosVisiveis
        );

        OrquestradorAgenteIaPort.ResultadoCoordenacaoAgente resultado =
                orquestradorAgentePort.coordenarOrientacaoEAcompanhamento(contextoSeguro);

        // 4. Output Guardrail (RNF03): garante que o agente não executou ferramenta não autorizada
        List<String> ferramentasExecutadas = politicaSeguranca.validarFerramentasExecutadasPeloAgente(
                resultado.ferramentasExecutadas(),
                ferramentasAutorizadas
        );

        SessaoOrientacaoAgente sessao = new SessaoOrientacaoAgente(
                colaborador.id(),
                sanitizacao.textoSanitizado(),
                String.join(",", ferramentasAutorizadas),
                String.join(",", ferramentasExecutadas),
                resultado.planoOrientacao(),
                String.join(" | ", resultado.marcosAcompanhamento()),
                sanitizacao.houveMascaramento(),
                resultado.origem()
        );
        SessaoOrientacaoAgente salva = sessaoRepository.save(sessao);

        return new SessaoOrientacaoAgenteResponseDTO(
                salva,
                ferramentasAutorizadas,
                ferramentasExecutadas,
                resultado.marcosAcompanhamento()
        );
    }

    @Transactional(readOnly = true)
    public List<SessaoOrientacaoAgenteResponseDTO> listarOrientacoesPorColaborador(Long colaboradorId) {
        colaboradorPort.buscarResumoPorId(colaboradorId);

        return sessaoRepository.findByColaboradorIdOrderByCriadoEmDescIdDesc(colaboradorId)
                .stream()
                .map(s -> new SessaoOrientacaoAgenteResponseDTO(
                        s,
                        dividirLista(s.getFerramentasAutorizadas(), ","),
                        dividirLista(s.getFerramentasExecutadas(), ","),
                        dividirLista(s.getMarcosAcompanhamento(), "\\s*\\|\\s*")
                ))
                .toList();
    }

    private List<String> dividirLista(String texto, String regexSeparador) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return Arrays.stream(texto.split(regexSeparador))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
