package com.gabrielpelincel.attd_project.modules.competencias.integration;

import com.gabrielpelincel.attd_project.modules.competencias.port.ClassificadorCompetenciaMlPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("RF02 / RNF01 / RNF04 - Testes do Adaptador REST: PythonMlRestAdapter")
class PythonMlRestAdapterTest {

    @Test
    @DisplayName("Deve classificar competência via serviço Python ML com sucesso")
    void deveClassificarViaServicoPythonComSucesso() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        server.expect(requestTo("http://ai-service:8000/ml/classificar"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"nivel\":\"AVANCADO\",\"confianca\":0.92,\"versaoModelo\":\"rf-competencias-v1.0.0\"}",
                        MediaType.APPLICATION_JSON));

        PythonMlRestAdapter adapter = new PythonMlRestAdapter(builder.build(), meterRegistry);
        ClassificadorCompetenciaMlPort.ResultadoClassificacaoMl resultado = adapter.classificar(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Engenheiro", 85.0, 5, 8, 10)
        );

        assertEquals(NivelCompetencia.AVANCADO, resultado.nivel());
        assertEquals(0.92, resultado.confianca());
        assertEquals("rf-competencias-v1.0.0", resultado.versaoModelo());
        assertEquals(PythonMlRestAdapter.ORIGEM_PYTHON_ML, resultado.origem());
        assertEquals(0.0, meterRegistry.counter("competencias.ml.fallback.total").count());
        server.verify();
    }

    @Test
    @DisplayName("RNF04 - Deve acionar fallback resiliente local quando serviço Python estiver indisponível")
    void deveAcionarFallbackQuandoPythonIndisponivel() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        server.expect(requestTo("http://ai-service:8000/ml/classificar"))
                .andRespond(withServerError());

        PythonMlRestAdapter adapter = new PythonMlRestAdapter(builder.build(), meterRegistry);

        ClassificadorCompetenciaMlPort.ResultadoClassificacaoMl especialista = adapter.classificar(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Arquiteto", 95.0, 10, 10, 10)
        );
        assertEquals(NivelCompetencia.ESPECIALISTA, especialista.nivel());
        assertEquals(PythonMlRestAdapter.ORIGEM_FALLBACK_LOCAL, especialista.origem());
        assertEquals(1.0, meterRegistry.counter("competencias.ml.fallback.total").count());
        server.verify();
    }

    @Test
    @DisplayName("Deve cobrir todas as faixas do fallback heurístico e nível desconhecido")
    void deveCobrirFaixasDeFallbackENivelDesconhecido() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        server.expect(requestTo("http://ai-service:8000/ml/classificar"))
                .andRespond(withSuccess("{\"nivel\":\"DESCONHECIDO\",\"confianca\":0.5,\"versaoModelo\":\"\"}", MediaType.APPLICATION_JSON));

        PythonMlRestAdapter adapter = new PythonMlRestAdapter(builder.build(), meterRegistry);
        ClassificadorCompetenciaMlPort.ResultadoClassificacaoMl desc = adapter.classificar(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Jr", 20.0, 0, 0, 0)
        );
        assertEquals(NivelCompetencia.INICIANTE, desc.nivel());
        assertEquals("python-ml-v1", desc.versaoModelo());

        assertEquals(NivelCompetencia.INICIANTE, adapter.classificarComFallbackLocal(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Jr", 30.0, 1, 1, 1)).nivel());
        assertEquals(NivelCompetencia.INTERMEDIARIO, adapter.classificarComFallbackLocal(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Pl", 65.0, 3, 2, 2)).nivel());
        assertEquals(NivelCompetencia.AVANCADO, adapter.classificarComFallbackLocal(
                new ClassificadorCompetenciaMlPort.DadosEntradaMl(1L, "Sr", 80.0, 6, 5, 5)).nivel());
    }
}
