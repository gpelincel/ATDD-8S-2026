package com.gabrielpelincel.attd_project.modules.competencias.service;

import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.competencias.domain.AvaliacaoCompetencia;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificacaoCompetenciaResponseDTO;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificarCompetenciaRequestDTO;
import com.gabrielpelincel.attd_project.modules.competencias.port.ClassificadorCompetenciaMlPort;
import com.gabrielpelincel.attd_project.modules.competencias.repository.AvaliacaoCompetenciaRepository;
import com.gabrielpelincel.attd_project.shared.config.CacheConfig;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CompetenciaService {

    private final AvaliacaoCompetenciaRepository avaliacaoRepository;
    private final ColaboradorPort colaboradorPort;
    private final ClassificadorCompetenciaMlPort classificadorMlPort;
    private final Timer classificacaoTimer;

    public CompetenciaService(AvaliacaoCompetenciaRepository avaliacaoRepository,
                              ColaboradorPort colaboradorPort,
                              ClassificadorCompetenciaMlPort classificadorMlPort,
                              MeterRegistry meterRegistry) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.colaboradorPort = colaboradorPort;
        this.classificadorMlPort = classificadorMlPort;
        this.classificacaoTimer = Timer.builder("competencias.classificacao.latencia")
                .description("Latência da classificação de competências via ML (RNF01 SLA <= 2s)")
                .serviceLevelObjectives(Duration.ofSeconds(2))
                .register(meterRegistry);
    }

    @Transactional
    @CachePut(value = CacheConfig.CACHE_CLASSIFICACOES, key = "#request.colaboradorId", condition = "#request != null && #request.colaboradorId != null")
    public ClassificacaoCompetenciaResponseDTO classificarCompetencia(ClassificarCompetenciaRequestDTO request) {
        validarRequest(request);

        long inicioNs = System.nanoTime();
        ColaboradorPort.ColaboradorResumo colaborador = colaboradorPort.buscarResumoPorId(request.getColaboradorId());

        ClassificadorCompetenciaMlPort.DadosEntradaMl entradaMl = new ClassificadorCompetenciaMlPort.DadosEntradaMl(
                colaborador.id(),
                colaborador.cargo(),
                request.getNotaTecnica(),
                request.getAnosExperiencia(),
                request.getProjetosEntregues(),
                request.getCursosConcluidos()
        );

        ClassificadorCompetenciaMlPort.ResultadoClassificacaoMl resultado = classificadorMlPort.classificar(entradaMl);

        long duracaoNs = System.nanoTime() - inicioNs;
        long duracaoMs = TimeUnit.NANOSECONDS.toMillis(duracaoNs);
        classificacaoTimer.record(duracaoNs, TimeUnit.NANOSECONDS);

        AvaliacaoCompetencia avaliacao = new AvaliacaoCompetencia(
                colaborador.id(),
                request.getNotaTecnica(),
                request.getAnosExperiencia(),
                request.getProjetosEntregues(),
                request.getCursosConcluidos(),
                resultado.nivel(),
                resultado.confianca(),
                resultado.versaoModelo(),
                resultado.origem(),
                duracaoMs
        );

        AvaliacaoCompetencia salva = avaliacaoRepository.save(avaliacao);
        colaboradorPort.atualizarNivelCompetencia(colaborador.id(), resultado.nivel());

        return new ClassificacaoCompetenciaResponseDTO(salva);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_CLASSIFICACOES, key = "#colaboradorId")
    public ClassificacaoCompetenciaResponseDTO consultarClassificacaoAtual(Long colaboradorId) {
        colaboradorPort.buscarResumoPorId(colaboradorId);

        AvaliacaoCompetencia ultima = avaliacaoRepository
                .findTopByColaboradorIdOrderByAvaliadoEmDescIdDesc(colaboradorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhuma classificação de competência encontrada para o colaborador ID: " + colaboradorId));

        return new ClassificacaoCompetenciaResponseDTO(ultima);
    }

    @Transactional(readOnly = true)
    public List<ClassificacaoCompetenciaResponseDTO> listarHistoricoColaborador(Long colaboradorId) {
        colaboradorPort.buscarResumoPorId(colaboradorId);

        return avaliacaoRepository.findByColaboradorIdOrderByAvaliadoEmDescIdDesc(colaboradorId)
                .stream()
                .map(ClassificacaoCompetenciaResponseDTO::new)
                .toList();
    }

    private void validarRequest(ClassificarCompetenciaRequestDTO request) {
        if (request == null || request.getColaboradorId() == null) {
            throw new IllegalArgumentException("O ID do colaborador é obrigatório para classificação.");
        }
        if (request.getNotaTecnica() == null || request.getNotaTecnica() < 0.0 || request.getNotaTecnica() > 100.0) {
            throw new IllegalArgumentException("A nota técnica deve estar entre 0 e 100.");
        }
        if (request.getAnosExperiencia() == null || request.getAnosExperiencia() < 0) {
            throw new IllegalArgumentException("Os anos de experiência não podem ser negativos.");
        }
        if (request.getProjetosEntregues() == null || request.getProjetosEntregues() < 0) {
            throw new IllegalArgumentException("A quantidade de projetos entregues não pode ser negativa.");
        }
        if (request.getCursosConcluidos() == null || request.getCursosConcluidos() < 0) {
            throw new IllegalArgumentException("A quantidade de cursos concluídos não pode ser negativa.");
        }
    }
}
