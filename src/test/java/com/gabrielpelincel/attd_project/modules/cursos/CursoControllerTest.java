package com.gabrielpelincel.attd_project.modules.cursos;

import com.gabrielpelincel.attd_project.modules.cursos.controller.CursoController;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoResponseDTO;
import com.gabrielpelincel.attd_project.modules.cursos.service.CursoService;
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
@DisplayName("RF01 - Testes do Controller: CursoController")
class CursoControllerTest {

    @Mock
    private CursoService cursoService;

    @InjectMocks
    private CursoController cursoController;

    @Test
    @DisplayName("POST /api/cursos, GET /api/cursos e GET /api/cursos/{id}")
    void deveOperarEndpointsDeCursos() {
        CursoResponseDTO dto = new CursoResponseDTO();
        dto.setId(10L);
        dto.setTitulo("RAG com Python");
        dto.setNivelRecomendado(NivelCompetencia.AVANCADO);

        when(cursoService.cadastrarCurso(any())).thenReturn(dto);
        when(cursoService.listarCursos("IA", NivelCompetencia.AVANCADO)).thenReturn(List.of(dto));
        when(cursoService.buscarPorId(10L)).thenReturn(dto);

        ResponseEntity<CursoResponseDTO> criado = cursoController.cadastrarCurso(new CursoRequestDTO());
        assertEquals(HttpStatus.CREATED, criado.getStatusCode());
        assertEquals(10L, criado.getBody().getId());

        ResponseEntity<List<CursoResponseDTO>> lista = cursoController.listarCursos("IA", NivelCompetencia.AVANCADO);
        assertEquals(HttpStatus.OK, lista.getStatusCode());
        assertEquals(1, lista.getBody().size());

        ResponseEntity<CursoResponseDTO> buscado = cursoController.buscarCurso(10L);
        assertEquals(HttpStatus.OK, buscado.getStatusCode());
        assertEquals("RAG com Python", buscado.getBody().getTitulo());
    }
}
