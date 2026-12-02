package com.gabrielpelincel.attd_project.modules.agentes.service;

import com.gabrielpelincel.attd_project.modules.agentes.domain.FerramentaAgente;
import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.shared.exception.AcessoAgenteNegadoException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Policy Enforcement Point (PEP) para segurança e governança dos Agentes de IA (RF04 / RNF03):
 * 1) Exige autorização explícita do colaborador antes de qualquer ação coordenada;
 * 2) Restringe as ferramentas acessíveis aos agentes via allowlist estrita;
 * 3) Protege dados pessoais mascarando PII (CPF, e-mail, telefone) e anonimizando identificadores.
 */
@Service
public class PoliticaSegurancaAgenteService {

    private static final List<String> FERRAMENTAS_PADRAO = List.of(
            FerramentaAgente.CONSULTAR_CATALOGO_CURSOS.name(),
            FerramentaAgente.MONTAR_PLANO_ESTUDOS.name(),
            FerramentaAgente.AGENDAR_CHECKIN_EVOLUCAO.name()
    );

    public void exigirAutorizacaoDoUsuario(ColaboradorPort.ColaboradorResumo colaborador,
                                           Boolean autorizacaoConfirmadaNaRequisicao) {
        if (Boolean.FALSE.equals(autorizacaoConfirmadaNaRequisicao)) {
            throw new AcessoAgenteNegadoException(
                    "Execução bloqueada: o usuário negou autorização para atuação dos agentes de IA.");
        }
        boolean autorizadoNoCadastro = colaborador.autorizacaoAgenteIa();
        boolean autorizadoNaSessao = Boolean.TRUE.equals(autorizacaoConfirmadaNaRequisicao);

        if (!autorizadoNoCadastro && !autorizadoNaSessao) {
            throw new AcessoAgenteNegadoException(
                    "Execução bloqueada (RF04/RNF03): o colaborador ID " + colaborador.id()
                            + " não concedeu autorização prévia para coordenação por agentes de IA.");
        }
    }

    public List<String> validarEscopoFerramentas(List<String> ferramentasSolicitadas) {
        if (ferramentasSolicitadas == null || ferramentasSolicitadas.isEmpty()) {
            return FERRAMENTAS_PADRAO;
        }

        Set<String> permitidas = FerramentaAgente.nomesFerramentasPermitidas();
        List<String> validadas = new ArrayList<>();

        for (String nome : ferramentasSolicitadas) {
            if (nome == null || nome.isBlank()) {
                continue;
            }
            String normalizado = nome.trim().toUpperCase(Locale.ROOT);
            if (!permitidas.contains(normalizado)) {
                throw new AcessoAgenteNegadoException(
                        "Acesso negado à ferramenta '" + normalizado
                                + "' (RNF03): ferramenta restrita ou fora da lista de permissões dos agentes.");
            }
            validadas.add(normalizado);
        }

        return validadas.isEmpty() ? FERRAMENTAS_PADRAO : List.copyOf(validadas);
    }

    public List<String> validarFerramentasExecutadasPeloAgente(List<String> executadas,
                                                               List<String> autorizadas) {
        if (executadas == null || executadas.isEmpty()) {
            return List.of();
        }
        for (String exec : executadas) {
            String normalizado = exec.trim().toUpperCase(Locale.ROOT);
            if (!autorizadas.contains(normalizado)) {
                throw new AcessoAgenteNegadoException(
                        "Violação de escopo detectada (RNF03): agente tentou executar ferramenta não autorizada: "
                                + normalizado);
            }
        }
        return executadas;
    }

    public ResultadoSanitizacao sanitizarTextoPii(String textoOriginal) {
        if (textoOriginal == null || textoOriginal.isBlank()) {
            return new ResultadoSanitizacao("Orientação contínua de desenvolvimento profissional", false);
        }

        String sanitizado = textoOriginal
                .replaceAll("[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}", "[EMAIL_PROTEGIDO]")
                .replaceAll("\\b\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}\\b", "[CPF_PROTEGIDO]")
                .replaceAll("\\b(?:\\(?\\d{2}\\)?\\s?)?9?\\d{4}-?\\d{4}\\b", "[TELEFONE_PROTEGIDO]");

        boolean houveMascaramento = !sanitizado.equals(textoOriginal);
        return new ResultadoSanitizacao(sanitizado, houveMascaramento);
    }

    public String gerarPseudonimoColaborador(Long colaboradorId) {
        return "COLAB-ANON-" + colaboradorId;
    }

    public record ResultadoSanitizacao(String textoSanitizado, boolean houveMascaramento) {}
}
