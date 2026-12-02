package com.gabrielpelincel.attd_project.modules.colaboradores;

import com.gabrielpelincel.attd_project.modules.colaboradores.controller.ColaboradorController;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.service.ColaboradorService;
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
@DisplayName("RF01 - Testes do Controller: ColaboradorController")
class ColaboradorControllerTest {

    @Mock
    private ColaboradorService colaboradorService;

    @InjectMocks
    private ColaboradorController colaboradorController;

    @Test
    @DisplayName("POST /api/colaboradores - Deve retornar 201 Created")
    void deveCadastrarColaborador() {
        ColaboradorResponseDTO dto = new ColaboradorResponseDTO();
        dto.setId(1L);
        dto.setNome("Ana");
        dto.setNivelCompetencia(NivelCompetencia.NAO_AVALIADO);

        when(colaboradorService.cadastrarColaborador(any())).thenReturn(dto);

        ResponseEntity<ColaboradorResponseDTO> response = colaboradorController.cadastrarColaborador(new ColaboradorRequestDTO());

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    @DisplayName("GET /api/colaboradores e GET /api/colaboradores/{id} - Deve retornar 200 OK")
    void deveConsultarColaboradores() {
        ColaboradorResponseDTO dto = new ColaboradorResponseDTO();
        dto.setId(2L);
        dto.setNome("Bruno");

        when(colaboradorService.listarColaboradores("TI")).thenReturn(List.of(dto));
        when(colaboradorService.buscarPorId(2L)).thenReturn(dto);

        ResponseEntity<List<ColaboradorResponseDTO>> lista = colaboradorController.listarColaboradores("TI");
        assertEquals(HttpStatus.OK, lista.getStatusCode());
        assertEquals(1, lista.getBody().size());

        ResponseEntity<ColaboradorResponseDTO> individual = colaboradorController.buscarColaborador(2L);
        assertEquals(HttpStatus.OK, individual.getStatusCode());
        assertEquals("Bruno", individual.getBody().getNome());
    }
}
