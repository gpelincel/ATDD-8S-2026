package com.gabrielpelincel.attd_project.modules.competencias.integration;

import com.gabrielpelincel.attd_project.modules.competencias.port.ClassificadorCompetenciaMlPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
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

/**
 * Adaptador REST para o serviço Python de Machine Learning (RF02).
 * Implementa timeouts rígidos (< 2s conforme RNF01) e fallback resiliente local
 * permitindo evolução e implantação independente do serviço de IA (RNF04).
 */
@Component
public class PythonMlRestAdapter implements ClassificadorCompetenciaMlPort {

    private static final Logger log = LoggerFactory.getLogger(PythonMlRestAdapter.class);
    public static final String ORIGEM_PYTHON_ML = "PYTHON_ML_SERVICE";
    public static final String ORIGEM_FALLBACK_LOCAL = "FALLBACK_LOCAL_RESILIENTE";

    private final RestClient restClient;
    private final MeterRegistry meterRegistry;

    @Autowired
    public PythonMlRestAdapter(
            @Value("${ai.service.base-url:http://localhost:8000}") String baseUrl,
            @Value("${ai.service.connect-timeout-ms:400}") int connectTimeoutMs,
            @Value("${ai.service.read-timeout-ms:1200}") int readTimeoutMs,
            MeterRegistry meterRegistry) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.meterRegistry = meterRegistry;
    }

    public PythonMlRestAdapter(RestClient restClient, MeterRegistry meterRegistry) {
        this.restClient = restClient;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public ResultadoClassificacaoMl classificar(DadosEntradaMl entrada) {
        try {
            PythonMlRequest payload = new PythonMlRequest(
                    entrada.colaboradorId(),
                    entrada.cargo(),
                    entrada.notaTecnica(),
                    entrada.anosExperiencia(),
                    entrada.projetosEntregues(),
                    entrada.cursosConcluidos()
            );

            PythonMlResponse response = restClient.post()
                    .uri("/ml/classificar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(PythonMlResponse.class);

            if (response != null && response.nivel() != null) {
                NivelCompetencia nivel = converterNivel(response.nivel());
                String versao = (response.versaoModelo() != null && !response.versaoModelo().isBlank())
                        ? response.versaoModelo()
                        : "python-ml-v1";
                return new ResultadoClassificacaoMl(nivel, response.confianca(), versao, ORIGEM_PYTHON_ML);
            }
        } catch (Exception ex) {
            log.warn("Serviço Python de ML indisponível ou acima do timeout ({}). Acionando fallback resiliente.", ex.getMessage());
        }

        meterRegistry.counter("competencias.ml.fallback.total").increment();
        return classificarComFallbackLocal(entrada);
    }

    ResultadoClassificacaoMl classificarComFallbackLocal(DadosEntradaMl entrada) {
        double score = (entrada.notaTecnica() * 0.5)
                + (Math.min(entrada.anosExperiencia(), 10) * 2.5)
                + (Math.min(entrada.projetosEntregues(), 10) * 1.5)
                + (Math.min(entrada.cursosConcluidos(), 10) * 1.0);

        NivelCompetencia nivel;
        if (score >= 82.0) {
            nivel = NivelCompetencia.ESPECIALISTA;
        } else if (score >= 62.0) {
            nivel = NivelCompetencia.AVANCADO;
        } else if (score >= 40.0) {
            nivel = NivelCompetencia.INTERMEDIARIO;
        } else {
            nivel = NivelCompetencia.INICIANTE;
        }

        return new ResultadoClassificacaoMl(nivel, 0.75, "fallback-heuristico-v1", ORIGEM_FALLBACK_LOCAL);
    }

    private NivelCompetencia converterNivel(String nivelTexto) {
        try {
            return NivelCompetencia.valueOf(nivelTexto.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return NivelCompetencia.INICIANTE;
        }
    }

    public record PythonMlRequest(
            Long colaboradorId,
            String cargo,
            double notaTecnica,
            int anosExperiencia,
            int projetosEntregues,
            int cursosConcluidos
    ) {}

    public record PythonMlResponse(
            String nivel,
            double confianca,
            String versaoModelo
    ) {}
}
