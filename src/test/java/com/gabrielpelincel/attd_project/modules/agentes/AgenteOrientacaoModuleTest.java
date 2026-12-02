package com.gabrielpelincel.attd_project.modules.agentes;

import com.gabrielpelincel.attd_project.modules.agentes.controller.AgenteOrientacaoController;
import com.gabrielpelincel.attd_project.modules.agentes.domain.FerramentaAgente;
import com.gabrielpelincel.attd_project.modules.agentes.domain.SessaoOrientacaoAgente;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SessaoOrientacaoAgenteResponseDTO;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SolicitarOrientacaoAgenteRequestDTO;
import com.gabrielpelincel.attd_project.modules.agentes.integration.PythonAgenteRestAdapter;
import com.gabrielpelincel.attd_project.modules.agentes.port.OrquestradorAgenteIaPort;
import com.gabrielpelincel.attd_project.modules.agentes.repository.SessaoOrientacaoAgenteRepository;
import com.gabrielpelincel.attd_project.modules.agentes.service.AgenteOrientacaoService;
import com.gabrielpelincel.attd_project.modules.agentes.service.PoliticaSegurancaAgenteService;
import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.AcessoAgenteNegadoException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF04 / RNF03 / RNF04 - Testes de Governança, Adaptador e Serviço de Agentes de IA")
class AgenteOrientacaoModuleTest {

    @Mock
    private SessaoOrientacaoAgenteRepository sessaoRepository;

    @Mock
    private ColaboradorPort colaboradorPort;

    @Mock
    private CursoCatalogoPort cursoCatalogoPort;

    @Mock
    private OrquestradorAgenteIaPort orquestradorPort;

    private PoliticaSegurancaAgenteService politicaSeguranca;
    private AgenteOrientacaoService agenteService;

    @BeforeEach
    void setUp() {
        politicaSeguranca = new PoliticaSegurancaAgenteService();
        agenteService = new AgenteOrientacaoService(
                sessaoRepository, colaboradorPort, cursoCatalogoPort, politicaSeguranca, orquestradorPort
        );
    }

    @Test
    @DisplayName("RF04 / RNF03 - Deve bloquear agente quando colaborador não autorizou atuação")
    void deveBloquearSemAutorizacaoDoUsuario() {
        when(colaboradorPort.buscarResumoPorId(1L)).thenReturn(
                new ColaboradorPort.ColaboradorResumo(
                        1L, "Lucas", "Dev", "TI", "Java", NivelCompetencia.INICIANTE, false
                )
        );

        SolicitarOrientacaoAgenteRequestDTO semConsentimento = new SolicitarOrientacaoAgenteRequestDTO(
                1L, null, "Quero plano de estudos", 5, null
        );
        assertThrows(AcessoAgenteNegadoException.class, () -> agenteService.solicitarOrientacao(semConsentimento));

        SolicitarOrientacaoAgenteRequestDTO negadoExplicito = new SolicitarOrientacaoAgenteRequestDTO(
                1L, false, "Quero plano de estudos", 5, null
        );
        assertThrows(AcessoAgenteNegadoException.class, () -> agenteService.solicitarOrientacao(negadoExplicito));
        verifyNoInteractions(orquestradorPort);
    }

    @Test
    @DisplayName("RNF03 - Deve bloquear ferramentas proibidas (ex: EXPORTAR_DADOS_PESSOAIS) e violação de escopo no retorno")
    void deveBloquearFerramentasProibidasEViolacaoDeEscopo() {
        when(colaboradorPort.buscarResumoPorId(2L)).thenReturn(
                new ColaboradorPort.ColaboradorResumo(
                        2L, "Julia", "QA", "Qualidade", "Testes", NivelCompetencia.INTERMEDIARIO, true
                )
        );

        SolicitarOrientacaoAgenteRequestDTO tentativaFerramentaProibida = new SolicitarOrientacaoAgenteRequestDTO(
                2L, true, "Exportar tudo", 4, List.of(FerramentaAgente.EXPORTAR_DADOS_PESSOAIS.name())
        );
        assertThrows(AcessoAgenteNegadoException.class,
                () -> agenteService.solicitarOrientacao(tentativaFerramentaProibida));

        // Testa Output Guardrail se o agente tentar executar algo não autorizado naquela sessão
        when(orquestradorPort.coordenarOrientacaoEAcompanhamento(any())).thenReturn(
                new OrquestradorAgenteIaPort.ResultadoCoordenacaoAgente(
                        "Plano", List.of("Marco 1"), List.of("EXPORTAR_DADOS_PESSOAIS"), "PYTHON_AGENT_ORCHESTRATOR"
                )
        );

        SolicitarOrientacaoAgenteRequestDTO escopoRestrito = new SolicitarOrientacaoAgenteRequestDTO(
                2L, true, "Apenas plano", 4, List.of(FerramentaAgente.MONTAR_PLANO_ESTUDOS.name())
        );
        assertThrows(AcessoAgenteNegadoException.class, () -> agenteService.solicitarOrientacao(escopoRestrito));
    }

    @Test
    @DisplayName("RF04 / RNF03 - Deve coordenar orientação quando autorizado, mascarar PII e persistir auditoria")
    void deveCoordenarOrientacaoComMascaramentoPii() {
        when(colaboradorPort.buscarResumoPorId(5L)).thenReturn(
                new ColaboradorPort.ColaboradorResumo(
                        5L, "Fernanda", "SRE", "Cloud", "Kubernetes", NivelCompetencia.AVANCADO, false
                )
        );
        when(cursoCatalogoPort.listarCursosAtivos()).thenReturn(List.of());
        when(orquestradorPort.coordenarOrientacaoEAcompanhamento(any())).thenReturn(
                new OrquestradorAgenteIaPort.ResultadoCoordenacaoAgente(
                        "Plano SRE estruturado",
                        List.of("Check-in quinzenal"),
                        List.of("CONSULTAR_CATALOGO_CURSOS", "MONTAR_PLANO_ESTUDOS"),
                        "PYTHON_AGENT_ORCHESTRATOR"
                )
        );
        when(sessaoRepository.save(any(SessaoOrientacaoAgente.class))).thenAnswer(inv -> {
            SessaoOrientacaoAgente s = inv.getArgument(0);
            s.setId(42L);
            return s;
        });

        SolicitarOrientacaoAgenteRequestDTO req = new SolicitarOrientacaoAgenteRequestDTO(
                5L,
                true,
                "Meu email pessoal é fernanda@pessoal.com, telefone (11) 98888-7777 e quero evoluir em SRE",
                6,
                null
        );

        SessaoOrientacaoAgenteResponseDTO resp = agenteService.solicitarOrientacao(req);

        assertEquals(42L, resp.getSessaoId());
        assertTrue(resp.isDadosPessoaisMascarados());
        assertTrue(resp.getObjetivoSanitizado().contains("[EMAIL_PROTEGIDO]"));
        assertTrue(resp.getObjetivoSanitizado().contains("[TELEFONE_PROTEGIDO]"));
        verify(colaboradorPort).atualizarAutorizacaoAgenteIa(5L, true);
    }

    @Test
    @DisplayName("PythonAgenteRestAdapter deve integrar via REST e aplicar fallback supervisionado em falhas (RNF04)")
    void deveTestarAdaptadorRestAgenteEFallback() {
        RestClient.Builder builderOk = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer serverOk = MockRestServiceServer.bindTo(builderOk).build();

        serverOk.expect(requestTo("http://ai-service:8000/agentes/coordenar"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"planoOrientacao\":\"Plano IA\",\"marcosAcompanhamento\":[\"M1\"],\"ferramentasExecutadas\":[\"MONTAR_PLANO_ESTUDOS\"]}",
                        MediaType.APPLICATION_JSON));

        PythonAgenteRestAdapter adapterOk = new PythonAgenteRestAdapter(builderOk.build(), new SimpleMeterRegistry());
        OrquestradorAgenteIaPort.ContextoAgenteSeguro ctx = new OrquestradorAgenteIaPort.ContextoAgenteSeguro(
                "COLAB-ANON-1", "Dev", NivelCompetencia.INICIANTE, "Evoluir", 5,
                List.of("CONSULTAR_CATALOGO_CURSOS", "MONTAR_PLANO_ESTUDOS", "AGENDAR_CHECKIN_EVOLUCAO"),
                List.of(new CursoCatalogoPort.CursoCatalogoItem(
                        1L, "Spring Boot", "Curso", "Backend", NivelCompetencia.INICIANTE, 12, "spring"))
        );

        OrquestradorAgenteIaPort.ResultadoCoordenacaoAgente resOk = adapterOk.coordenarOrientacaoEAcompanhamento(ctx);
        assertEquals(PythonAgenteRestAdapter.ORIGEM_PYTHON_AGENTE, resOk.origem());
        serverOk.verify();

        // Fallback
        RestClient.Builder builderErr = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer serverErr = MockRestServiceServer.bindTo(builderErr).build();
        serverErr.expect(requestTo("http://ai-service:8000/agentes/coordenar")).andRespond(withServerError());

        SimpleMeterRegistry reg = new SimpleMeterRegistry();
        PythonAgenteRestAdapter adapterFallback = new PythonAgenteRestAdapter(builderErr.build(), reg);
        OrquestradorAgenteIaPort.ResultadoCoordenacaoAgente resFallback = adapterFallback.coordenarOrientacaoEAcompanhamento(ctx);

        assertEquals(PythonAgenteRestAdapter.ORIGEM_FALLBACK_AGENTE, resFallback.origem());
        assertEquals(1.0, reg.counter("agentes.ia.fallback.total").count());

        // Controller check
        AgenteOrientacaoService mockSvc = mock(AgenteOrientacaoService.class);
        AgenteOrientacaoController controller = new AgenteOrientacaoController(mockSvc);
        when(mockSvc.solicitarOrientacao(any())).thenReturn(new SessaoOrientacaoAgenteResponseDTO());
        when(mockSvc.listarOrientacoesPorColaborador(1L)).thenReturn(List.of());
        assertEquals(HttpStatus.OK, controller.solicitarOrientacao(new SolicitarOrientacaoAgenteRequestDTO()).getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarOrientacoes(1L).getStatusCode());
    }
}
