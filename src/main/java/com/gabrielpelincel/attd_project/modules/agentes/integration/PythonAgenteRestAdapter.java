package com.gabrielpelincel.attd_project.modules.agentes.integration;

import com.gabrielpelincel.attd_project.modules.agentes.domain.FerramentaAgente;
import com.gabrielpelincel.attd_project.modules.agentes.port.OrquestradorAgenteIaPort;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador REST para o Coordenador de Agentes de IA em Python (RF04).
 * Mantém resiliência e evolução independente (RNF04) via fallback local supervisionado.
 */
@Component
public class PythonAgenteRestAdapter implements OrquestradorAgenteIaPort {

    private static final Logger log = LoggerFactory.getLogger(PythonAgenteRestAdapter.class);
    public static final String ORIGEM_PYTHON_AGENTE = "PYTHON_AGENT_ORCHESTRATOR";
    public static final String ORIGEM_FALLBACK_AGENTE = "FALLBACK_AGENTE_SUPERVISIONADO";

    private final RestClient restClient;
    private final MeterRegistry meterRegistry;

    @Autowired
    public PythonAgenteRestAdapter(
            @Value("${ai.service.base-url:http://localhost:8000}") String baseUrl,
            @Value("${ai.service.connect-timeout-ms:400}") int connectTimeoutMs,
            @Value("${ai.service.read-timeout-ms:1800}") int readTimeoutMs,
            MeterRegistry meterRegistry) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.meterRegistry = meterRegistry;
    }

    public PythonAgenteRestAdapter(RestClient restClient, MeterRegistry meterRegistry) {
        this.restClient = restClient;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public ResultadoCoordenacaoAgente coordenarOrientacaoEAcompanhamento(ContextoAgenteSeguro contexto) {
        try {
            PythonAgenteResponse response = restClient.post()
                    .uri("/agentes/coordenar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(contexto)
                    .retrieve()
                    .body(PythonAgenteResponse.class);

            if (response != null && response.planoOrientacao() != null) {
                return new ResultadoCoordenacaoAgente(
                        response.planoOrientacao(),
                        response.marcosAcompanhamento() != null ? response.marcosAcompanhamento() : List.of(),
                        response.ferramentasExecutadas() != null ? response.ferramentasExecutadas() : List.of(),
                        ORIGEM_PYTHON_AGENTE
                );
            }
        } catch (Exception ex) {
            log.warn("Orquestrador Python de Agentes indisponível ({}). Acionando plano supervisionado local.", ex.getMessage());
        }

        meterRegistry.counter("agentes.ia.fallback.total").increment();
        return gerarCoordenacaoLocalResiliente(contexto);
    }

    ResultadoCoordenacaoAgente gerarCoordenacaoLocalResiliente(ContextoAgenteSeguro contexto) {
        List<String> executadas = new ArrayList<>();
        StringBuilder plano = new StringBuilder();
        plano.append("Plano coordenado para ").append(contexto.pseudonimoColaborador())
                .append(" (Cargo: ").append(contexto.cargo())
                .append(", Nível atual: ").append(contexto.nivelAtual()).append("). ");

        if (contexto.ferramentasPermitidas().contains(FerramentaAgente.CONSULTAR_CATALOGO_CURSOS.name())
                && !contexto.cursosPermitidosParaConsulta().isEmpty()) {
            executadas.add(FerramentaAgente.CONSULTAR_CATALOGO_CURSOS.name());
            CursoCatalogoPort.CursoCatalogoItem cursoFoco = contexto.cursosPermitidosParaConsulta().get(0);
            plano.append("Curso prioritário selecionado: '").append(cursoFoco.titulo()).append("'. ");
        }

        if (contexto.ferramentasPermitidas().contains(FerramentaAgente.MONTAR_PLANO_ESTUDOS.name())) {
            executadas.add(FerramentaAgente.MONTAR_PLANO_ESTUDOS.name());
            plano.append("Dedicação recomendada: ").append(contexto.disponibilidadeSemanalHoras())
                    .append("h/semana focadas em: ").append(contexto.objetivoSanitizado()).append(".");
        }

        List<String> marcos = new ArrayList<>();
        if (contexto.ferramentasPermitidas().contains(FerramentaAgente.AGENDAR_CHECKIN_EVOLUCAO.name())) {
            executadas.add(FerramentaAgente.AGENDAR_CHECKIN_EVOLUCAO.name());
            marcos.add("Semana 2: Check-in de revisão prática dos módulos iniciais");
            marcos.add("Semana 4: Avaliação intermediária de evolução de competência");
        } else {
            marcos.add("Acompanhamento assíncrono sob demanda do colaborador");
        }

        return new ResultadoCoordenacaoAgente(plano.toString(), marcos, executadas, ORIGEM_FALLBACK_AGENTE);
    }

    public record PythonAgenteResponse(
            String planoOrientacao,
            List<String> marcosAcompanhamento,
            List<String> ferramentasExecutadas
    ) {}
}
