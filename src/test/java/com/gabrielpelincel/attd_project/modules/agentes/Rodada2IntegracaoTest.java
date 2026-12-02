package com.gabrielpelincel.attd_project.modules.agentes;

import com.gabrielpelincel.attd_project.modules.agentes.dto.SessaoOrientacaoAgenteResponseDTO;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SolicitarOrientacaoAgenteRequestDTO;
import com.gabrielpelincel.attd_project.modules.agentes.service.AgenteOrientacaoService;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.service.ColaboradorService;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.service.CursoService;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.RecomendacaoResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.SolicitarRecomendacaoRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.service.RecomendacaoRagService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.AcessoAgenteNegadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "ai.service.base-url=http://127.0.0.1:59999",
        "ai.service.connect-timeout-ms=80",
        "ai.service.read-timeout-ms=120"
})
@DisplayName("Integração Rodada 2: RF03 (RAG Documentos) + RF04 (Agentes IA) + RNF03 (Autorização, Escopo e PII)")
class Rodada2IntegracaoTest {

    @Autowired
    private ColaboradorService colaboradorService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private RecomendacaoRagService recomendacaoService;

    @Autowired
    private AgenteOrientacaoService agenteOrientacaoService;

    @Test
    @DisplayName("Deve recomendar cursos via RAG sobre documentos institucionais (RF03) e governar agentes com autorização e proteção de PII (RF04/RNF03)")
    void deveExecutarFluxoCompletoRodada2() {
        ColaboradorResponseDTO colab = colaboradorService.cadastrarColaborador(
                new ColaboradorRequestDTO(
                        "Rafael Mendes",
                        "rafael.mendes@corporativo.com",
                        "Engenheiro de Plataforma",
                        "Arquitetura & Cloud",
                        "Java, Docker",
                        false // Inicia sem consentimento para agentes de IA
                )
        );

        cursoService.cadastrarCurso(new CursoRequestDTO(
                "Arquitetura de Sistemas com RAG e Agentes",
                "Integração segura de LLMs, RAG institucional e governança",
                "Arquitetura & Cloud",
                NivelCompetencia.INTERMEDIARIO,
                20,
                "rag,agentes,arquitetura,seguranca"
        ));

        recomendacaoService.cadastrarDocumento(new DocumentoInstitucionalRequestDTO(
                "Política Corporativa de Arquitetura Inteligente 2026",
                "Arquitetura",
                "Engenheiros de Plataforma devem priorizar formação em RAG institucional, agentes supervisionados e proteção de dados LGPD.",
                "rag,agentes,arquitetura,lgpd"
        ));

        // RF03: Recomendação personalizada fundamentada no documento institucional recém-cadastrado
        RecomendacaoResponseDTO recomendacao = recomendacaoService.gerarRecomendacaoParaColaborador(
                colab.getId(),
                new SolicitarRecomendacaoRequestDTO("Evoluir em arquitetura com RAG e agentes")
        );
        assertFalse(recomendacao.getCursosRecomendados().isEmpty());
        assertTrue(recomendacao.getFontesInstitucionaisCitadas()
                .contains("Política Corporativa de Arquitetura Inteligente 2026"));

        // RF04 + RNF03: Sem autorização do colaborador, o agente é bloqueado imediatamente
        assertThrows(AcessoAgenteNegadoException.class, () ->
                agenteOrientacaoService.solicitarOrientacao(new SolicitarOrientacaoAgenteRequestDTO(
                        colab.getId(), null, "Montar trilha", 5, null
                ))
        );

        // Concede autorização explícita ao colaborador
        colaboradorService.alterarConsentimentoAgenteIa(colab.getId(), true);

        // Tentativa de acionar ferramenta proibida ainda é bloqueada (RNF03)
        assertThrows(AcessoAgenteNegadoException.class, () ->
                agenteOrientacaoService.solicitarOrientacao(new SolicitarOrientacaoAgenteRequestDTO(
                        colab.getId(), true, "Tentar exportar", 5, List.of("EXPORTAR_DADOS_PESSOAIS")
                ))
        );

        // Execução legítima com mascaramento automático de CPF/e-mail no texto (RNF03)
        SessaoOrientacaoAgenteResponseDTO sessao = agenteOrientacaoService.solicitarOrientacao(
                new SolicitarOrientacaoAgenteRequestDTO(
                        colab.getId(),
                        true,
                        "Meu CPF é 111.222.333-44, quero acompanhamento semanal em arquitetura RAG",
                        6,
                        List.of("CONSULTAR_CATALOGO_CURSOS", "MONTAR_PLANO_ESTUDOS", "AGENDAR_CHECKIN_EVOLUCAO")
                )
        );

        assertNotNull(sessao.getSessaoId());
        assertTrue(sessao.isDadosPessoaisMascarados());
        assertFalse(sessao.getObjetivoSanitizado().contains("111.222.333-44"));
        assertTrue(sessao.getObjetivoSanitizado().contains("[CPF_PROTEGIDO]"));
        assertFalse(sessao.getMarcosAcompanhamento().isEmpty());
        assertEquals(1, agenteOrientacaoService.listarOrientacoesPorColaborador(colab.getId()).size());
    }
}
