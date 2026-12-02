package com.gabrielpelincel.attd_project.modules.competencias;

import com.gabrielpelincel.attd_project.modules.competencias.controller.CompetenciaController;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificacaoCompetenciaResponseDTO;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificarCompetenciaRequestDTO;
import com.gabrielpelincel.attd_project.modules.competencias.service.CompetenciaService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF02 - Testes do Controller: CompetenciaController")
class CompetenciaControllerTest {

    @Mock
    private CompetenciaService competenciaService;

    @InjectMocks
    private CompetenciaController competenciaController;

    @Test
    @DisplayName("POST /api/competencias/classificar e GET consultas de classificação")
    void deveOperarEndpointsDeCompetencia() {
        ClassificacaoCompetenciaResponseDTO dto = new ClassificacaoCompetenciaResponseDTO();
        dto.setAvaliacaoId(1L);
        dto.setColaboradorId(5L);
        dto.setNivelCompetencia(NivelCompetencia.ESPECIALISTA);

        when(competenciaService.classificarCompetencia(any())).thenReturn(dto);
        when(competenciaService.consultarClassificacaoAtual(5L)).thenReturn(dto);
        when(competenciaService.listarHistoricoColaborador(5L)).thenReturn(List.of(dto));

        ResponseEntity<ClassificacaoCompetenciaResponseDTO> respClassificar =
                competenciaController.classificarCompetencia(new ClassificarCompetenciaRequestDTO());
        assertEquals(HttpStatus.OK, respClassificar.getStatusCode());
        assertEquals(NivelCompetencia.ESPECIALISTA, respClassificar.getBody().getNivelCompetencia());

        ResponseEntity<ClassificacaoCompetenciaResponseDTO> respAtual =
                competenciaController.consultarClassificacaoAtual(5L);
        assertEquals(HttpStatus.OK, respAtual.getStatusCode());
        assertEquals(5L, respAtual.getBody().getColaboradorId());

        ResponseEntity<List<ClassificacaoCompetenciaResponseDTO>> respHist =
                competenciaController.listarHistorico(5L);
        assertEquals(HttpStatus.OK, respHist.getStatusCode());
        assertEquals(1, respHist.getBody().size());
    }
}
