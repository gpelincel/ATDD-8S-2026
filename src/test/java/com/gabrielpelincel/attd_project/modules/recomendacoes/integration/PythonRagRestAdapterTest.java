package com.gabrielpelincel.attd_project.modules.recomendacoes.integration;

import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.port.MotorRagPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("RF03 / RNF04 - Testes do Adaptador REST RAG: PythonRagRestAdapter")
class PythonRagRestAdapterTest {

    @Test
    @DisplayName("Deve obter recomendações fundamentadas em documentos via serviço Python RAG")
    void deveRecomendarViaPythonRagComSucesso() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        String jsonResp = """
                {
                  "cursosRecomendados": [
                    {"cursoId": 10, "titulo": "RAG Corporativo", "scoreRelevancia": 0.94, "justificativaDocumental": "Diretriz de IA"}
                  ],
                  "fontesDocumentais": ["Diretriz Institucional de IA"],
                  "sinteseOrientadora": "Recomendado conforme diretriz."
                }
                """;

        server.expect(requestTo("http://ai-service:8000/rag/recomendar"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(jsonResp, MediaType.APPLICATION_JSON));

        PythonRagRestAdapter adapter = new PythonRagRestAdapter(builder.build(), meterRegistry);
        MotorRagPort.ResultadoRag resultado = adapter.recomendarCursosComRag(criarContextoExemplo());

        assertEquals(PythonRagRestAdapter.ORIGEM_PYTHON_RAG, resultado.origem());
        assertEquals(1, resultado.cursosRecomendados().size());
        assertEquals("Diretriz Institucional de IA", resultado.fontesDocumentais().get(0));
        server.verify();
    }

    @Test
    @DisplayName("RNF04 - Deve aplicar fallback lexical local sobre documentos institucionais quando Python RAG falhar")
    void deveAplicarFallbackLexicalQuandoPythonRagIndisponivel() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ai-service:8000");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        server.expect(requestTo("http://ai-service:8000/rag/recomendar"))
                .andRespond(withServerError());

        PythonRagRestAdapter adapter = new PythonRagRestAdapter(builder.build(), meterRegistry);
        MotorRagPort.ResultadoRag resultado = adapter.recomendarCursosComRag(criarContextoExemplo());

        assertEquals(PythonRagRestAdapter.ORIGEM_FALLBACK_RAG, resultado.origem());
        assertFalse(resultado.cursosRecomendados().isEmpty());
        assertFalse(resultado.fontesDocumentais().isEmpty());
        assertEquals(1.0, meterRegistry.counter("recomendacoes.rag.fallback.total").count());
        server.verify();
    }

    private MotorRagPort.ContextoRecomendacaoRag criarContextoExemplo() {
        return new MotorRagPort.ContextoRecomendacaoRag(
                "COLAB#1",
                "Engenheiro Backend",
                "TI",
                NivelCompetencia.INICIANTE,
                "Java, SQL",
                "Aprender arquitetura Spring Boot e mensageria",
                List.of(
                        new CursoCatalogoPort.CursoCatalogoItem(
                                10L, "Spring Boot Modular", "Arquitetura evolutiva", "Backend",
                                NivelCompetencia.INTERMEDIARIO, 20, "spring,java,arquitetura"
                        )
                ),
                List.of(
                        new MotorRagPort.TrechoInstitucional(
                                1L, "Padrões de Arquitetura Corporativa", "Engenharia",
                                "Sistemas corporativos utilizam Spring Boot modular e RabbitMQ.", "spring,arquitetura,rabbitmq"
                        )
                )
        );
    }
}
