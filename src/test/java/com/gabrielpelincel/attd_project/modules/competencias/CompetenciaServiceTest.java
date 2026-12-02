package com.gabrielpelincel.attd_project.modules.competencias;

import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.competencias.domain.AvaliacaoCompetencia;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificacaoCompetenciaResponseDTO;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificarCompetenciaRequestDTO;
import com.gabrielpelincel.attd_project.modules.competencias.port.ClassificadorCompetenciaMlPort;
import com.gabrielpelincel.attd_project.modules.competencias.repository.AvaliacaoCompetenciaRepository;
import com.gabrielpelincel.attd_project.modules.competencias.service.CompetenciaService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF02 / RNF01 - Testes de Serviço: CompetenciaService")
class CompetenciaServiceTest {

    @Mock
    private AvaliacaoCompetenciaRepository avaliacaoRepository;

    @Mock
    private ColaboradorPort colaboradorPort;

    @Mock
    private ClassificadorCompetenciaMlPort classificadorMlPort;

    private SimpleMeterRegistry meterRegistry;
    private CompetenciaService competenciaService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        competenciaService = new CompetenciaService(
                avaliacaoRepository, colaboradorPort, classificadorMlPort, meterRegistry
        );
    }

    @Test
    @DisplayName("Deve classificar competência via ML, registrar métrica de latência e atualizar colaborador")
    void deveClassificarCompetenciaERegistrarMetricas() {
        ColaboradorPort.ColaboradorResumo resumo = new ColaboradorPort.ColaboradorResumo(
                1L, "Ana", "Engenheira", "TI", "Java", NivelCompetencia.NAO_AVALIADO, false
        );
        when(colaboradorPort.buscarResumoPorId(1L)).thenReturn(resumo);
        when(classificadorMlPort.classificar(any())).thenReturn(
                new ClassificadorCompetenciaMlPort.ResultadoClassificacaoMl(
                        NivelCompetencia.AVANCADO, 0.91, "rf-v1", "PYTHON_ML_SERVICE"
                )
        );
        when(avaliacaoRepository.save(any(AvaliacaoCompetencia.class))).thenAnswer(inv -> {
            AvaliacaoCompetencia av = inv.getArgument(0);
            av.setId(100L);
            return av;
        });

        ClassificarCompetenciaRequestDTO request = new ClassificarCompetenciaRequestDTO(1L, 88.0, 5, 6, 8);
        ClassificacaoCompetenciaResponseDTO response = competenciaService.classificarCompetencia(request);

        assertEquals(100L, response.getAvaliacaoId());
        assertEquals(NivelCompetencia.AVANCADO, response.getNivelCompetencia());
        assertEquals(0.91, response.getConfiancaModelo());
        assertEquals(1L, meterRegistry.timer("competencias.classificacao.latencia").count());

        verify(colaboradorPort).atualizarNivelCompetencia(1L, NivelCompetencia.AVANCADO);
    }

    @Test
    @DisplayName("Deve validar parâmetros inválidos na classificação de competência")
    void deveValidarParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> competenciaService.classificarCompetencia(null));
        assertThrows(IllegalArgumentException.class, () -> competenciaService.classificarCompetencia(
                new ClassificarCompetenciaRequestDTO(1L, 120.0, 2, 2, 2)));
        assertThrows(IllegalArgumentException.class, () -> competenciaService.classificarCompetencia(
                new ClassificarCompetenciaRequestDTO(1L, 80.0, -1, 2, 2)));
        assertThrows(IllegalArgumentException.class, () -> competenciaService.classificarCompetencia(
                new ClassificarCompetenciaRequestDTO(1L, 80.0, 2, -1, 2)));
        assertThrows(IllegalArgumentException.class, () -> competenciaService.classificarCompetencia(
                new ClassificarCompetenciaRequestDTO(1L, 80.0, 2, 2, -1)));
    }

    @Test
    @DisplayName("Deve consultar classificação atual e histórico ou lançar 404 quando sem avaliação")
    void deveConsultarClassificacaoEHistorico() {
        ColaboradorPort.ColaboradorResumo resumo = new ColaboradorPort.ColaboradorResumo(
                2L, "Carlos", "Dev", "TI", "Python", NivelCompetencia.INTERMEDIARIO, false
        );
        AvaliacaoCompetencia av = new AvaliacaoCompetencia(
                2L, 70.0, 3, 4, 5, NivelCompetencia.INTERMEDIARIO, 0.85, "rf-v1", "PYTHON_ML_SERVICE", 12L
        );
        av.setId(50L);

        when(colaboradorPort.buscarResumoPorId(2L)).thenReturn(resumo);
        when(avaliacaoRepository.findTopByColaboradorIdOrderByAvaliadoEmDescIdDesc(2L)).thenReturn(Optional.of(av));
        when(avaliacaoRepository.findByColaboradorIdOrderByAvaliadoEmDescIdDesc(2L)).thenReturn(List.of(av));

        ClassificacaoCompetenciaResponseDTO atual = competenciaService.consultarClassificacaoAtual(2L);
        assertEquals(NivelCompetencia.INTERMEDIARIO, atual.getNivelCompetencia());

        List<ClassificacaoCompetenciaResponseDTO> historico = competenciaService.listarHistoricoColaborador(2L);
        assertEquals(1, historico.size());

        when(avaliacaoRepository.findTopByColaboradorIdOrderByAvaliadoEmDescIdDesc(2L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> competenciaService.consultarClassificacaoAtual(2L));
    }
}
