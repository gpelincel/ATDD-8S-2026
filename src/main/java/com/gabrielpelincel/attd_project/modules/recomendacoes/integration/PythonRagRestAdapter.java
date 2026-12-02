package com.gabrielpelincel.attd_project.modules.recomendacoes.integration;

import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.port.MotorRagPort;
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
import java.util.*;

/**
 * Adaptador REST para o motor RAG em Python (RF03).
 * Possui fallback lexical local resiliente para garantir evolução independente do serviço de IA (RNF04).
 */
@Component
public class PythonRagRestAdapter implements MotorRagPort {

    private static final Logger log = LoggerFactory.getLogger(PythonRagRestAdapter.class);
    public static final String ORIGEM_PYTHON_RAG = "PYTHON_RAG_SERVICE";
    public static final String ORIGEM_FALLBACK_RAG = "FALLBACK_RAG_LOCAL";

    private final RestClient restClient;
    private final MeterRegistry meterRegistry;

    @Autowired
    public PythonRagRestAdapter(
            @Value("${ai.service.base-url:http://localhost:8000}") String baseUrl,
            @Value("${ai.service.connect-timeout-ms:400}") int connectTimeoutMs,
            @Value("${ai.service.read-timeout-ms:1500}") int readTimeoutMs,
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

    public PythonRagRestAdapter(RestClient restClient, MeterRegistry meterRegistry) {
        this.restClient = restClient;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public ResultadoRag recomendarCursosComRag(ContextoRecomendacaoRag contexto) {
        try {
            PythonRagResponse response = restClient.post()
                    .uri("/rag/recomendar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(contexto)
                    .retrieve()
                    .body(PythonRagResponse.class);

            if (response != null && response.cursosRecomendados() != null) {
                return new ResultadoRag(
                        response.cursosRecomendados(),
                        response.fontesDocumentais() != null ? response.fontesDocumentais() : List.of(),
                        response.sinteseOrientadora() != null ? response.sinteseOrientadora() : "",
                        ORIGEM_PYTHON_RAG
                );
            }
        } catch (Exception ex) {
            log.warn("Serviço Python RAG indisponível ({}). Aplicando recuperação lexical local.", ex.getMessage());
        }

        meterRegistry.counter("recomendacoes.rag.fallback.total").increment();
        return recuperarELocalmenteRecomendar(contexto);
    }

    ResultadoRag recuperarELocalmenteRecomendar(ContextoRecomendacaoRag contexto) {
        Set<String> termosConsulta = extrairTermos(
                (contexto.cargo() != null ? contexto.cargo() : "") + " "
                        + (contexto.departamento() != null ? contexto.departamento() : "") + " "
                        + (contexto.objetivoAprendizagem() != null ? contexto.objetivoAprendizagem() : "") + " "
                        + (contexto.competenciasAtuais() != null ? contexto.competenciasAtuais() : "")
        );

        List<TrechoPontuado> docsOrdenados = contexto.documentosInstitucionais().stream()
                .map(doc -> new TrechoPontuado(doc, calcularAfinidadeTexto(
                        termosConsulta, doc.titulo() + " " + doc.conteudo() + " " + doc.palavrasChave())))
                .sorted(Comparator.comparingDouble(TrechoPontuado::score).reversed())
                .limit(2)
                .toList();

        List<String> fontes = docsOrdenados.stream()
                .map(tp -> tp.doc().titulo())
                .toList();

        Set<String> termosEnriquecidosComRag = new HashSet<>(termosConsulta);
        for (TrechoPontuado tp : docsOrdenados) {
            termosEnriquecidosComRag.addAll(extrairTermos(tp.doc().conteudo() + " " + tp.doc().palavrasChave()));
        }

        NivelCompetencia nivelAlvo = proximoNivelEvolutivo(contexto.nivelAtual());
        String fontePrincipal = fontes.isEmpty() ? "Diretrizes Corporativas Gerais" : fontes.get(0);

        List<ItemCursoRecomendado> recomendados = contexto.catalogoDisponivel().stream()
                .map(curso -> {
                    double scoreTexto = calcularAfinidadeTexto(
                            termosEnriquecidosComRag,
                            curso.titulo() + " " + curso.descricao() + " " + curso.trilha() + " " + curso.tags()
                    );
                    double bonusNivel = (curso.nivelRecomendado() == nivelAlvo) ? 0.35
                            : (curso.nivelRecomendado() == contexto.nivelAtual() ? 0.20 : 0.05);
                    double scoreFinal = Math.min(0.99, Math.round((scoreTexto + bonusNivel) * 100.0) / 100.0);
                    return new ItemCursoRecomendado(
                            curso.id(),
                            curso.titulo(),
                            scoreFinal,
                            "Alinhado ao documento institucional '" + fontePrincipal + "' para evolução rumo a " + nivelAlvo
                    );
                })
                .sorted(Comparator.comparingDouble(ItemCursoRecomendado::scoreRelevancia).reversed())
                .limit(3)
                .toList();

        String sintese = "Recomendações fundamentadas nos documentos institucionais "
                + fontes + " para o cargo '" + contexto.cargo() + "' (evolução para " + nivelAlvo + ").";

        return new ResultadoRag(recomendados, fontes, sintese, ORIGEM_FALLBACK_RAG);
    }

    private NivelCompetencia proximoNivelEvolutivo(NivelCompetencia atual) {
        if (atual == null || atual == NivelCompetencia.NAO_AVALIADO) {
            return NivelCompetencia.INICIANTE;
        }
        return switch (atual) {
            case INICIANTE -> NivelCompetencia.INTERMEDIARIO;
            case INTERMEDIARIO -> NivelCompetencia.AVANCADO;
            case AVANCADO, ESPECIALISTA -> NivelCompetencia.ESPECIALISTA;
            default -> NivelCompetencia.INICIANTE;
        };
    }

    private Set<String> extrairTermos(String texto) {
        if (texto == null || texto.isBlank()) {
            return Set.of();
        }
        Set<String> termos = new HashSet<>();
        for (String token : texto.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (token.length() >= 3) {
                termos.add(token);
            }
        }
        return termos;
    }

    private double calcularAfinidadeTexto(Set<String> termosBase, String textoAlvo) {
        if (termosBase.isEmpty()) {
            return 0.1;
        }
        Set<String> termosAlvo = extrairTermos(textoAlvo);
        if (termosAlvo.isEmpty()) {
            return 0.05;
        }
        long intersecao = termosBase.stream().filter(termosAlvo::contains).count();
        return Math.min(0.64, (double) intersecao / Math.max(3, Math.min(termosBase.size(), 8)));
    }

    private record TrechoPontuado(TrechoInstitucional doc, double score) {}

    public record PythonRagResponse(
            List<ItemCursoRecomendado> cursosRecomendados,
            List<String> fontesDocumentais,
            String sinteseOrientadora
    ) {}
}
