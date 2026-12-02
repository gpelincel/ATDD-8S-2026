package com.gabrielpelincel.attd_project.modules.cursos;

import com.gabrielpelincel.attd_project.modules.cursos.domain.Curso;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoResponseDTO;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.cursos.repository.CursoRepository;
import com.gabrielpelincel.attd_project.modules.cursos.service.CursoService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF01 - Testes de Serviço: CursoService")
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @InjectMocks
    private CursoService cursoService;

    @Test
    @DisplayName("Deve cadastrar curso corporativo com sucesso e aplicar nível INICIANTE quando omitido")
    void deveCadastrarCursoComSucesso() {
        CursoRequestDTO request = new CursoRequestDTO(
                "Arquitetura Hexagonal em Spring Boot",
                "Curso prático de arquitetura evolutiva",
                "Engenharia de Software",
                null,
                24,
                "java,arquitetura,spring"
        );

        when(cursoRepository.save(any(Curso.class))).thenAnswer(inv -> {
            Curso c = inv.getArgument(0);
            c.setId(7L);
            return c;
        });

        CursoResponseDTO response = cursoService.cadastrarCurso(request);

        assertEquals(7L, response.getId());
        assertEquals(NivelCompetencia.INICIANTE, response.getNivelRecomendado());
        assertEquals(24, response.getCargaHorariaHoras());
        assertTrue(response.isAtivo());
    }

    @Test
    @DisplayName("Deve validar campos obrigatórios no cadastro de curso")
    void deveValidarCadastroCurso() {
        assertThrows(IllegalArgumentException.class, () -> cursoService.cadastrarCurso(null));
        assertThrows(IllegalArgumentException.class, () -> cursoService.cadastrarCurso(
                new CursoRequestDTO(" ", "Desc", "TI", NivelCompetencia.INICIANTE, 10, null)));
        assertThrows(IllegalArgumentException.class, () -> cursoService.cadastrarCurso(
                new CursoRequestDTO("Java", "Desc", "TI", NivelCompetencia.INICIANTE, 0, null)));
    }

    @Test
    @DisplayName("Deve listar cursos cobrindo todos os filtros (trilha, nível, ambos e geral)")
    void deveListarCursosComFiltros() {
        Curso curso = new Curso("ML Aplicado", "Scikit-learn", "Dados", NivelCompetencia.AVANCADO, 30, "ml,python");
        curso.setId(1L);

        when(cursoRepository.findByAtivoTrue()).thenReturn(List.of(curso));
        when(cursoRepository.findByTrilhaIgnoreCaseAndAtivoTrue("Dados")).thenReturn(List.of(curso));
        when(cursoRepository.findByNivelRecomendadoAndAtivoTrue(NivelCompetencia.AVANCADO)).thenReturn(List.of(curso));
        when(cursoRepository.findByTrilhaIgnoreCaseAndNivelRecomendadoAndAtivoTrue("Dados", NivelCompetencia.AVANCADO))
                .thenReturn(List.of(curso));

        assertEquals(1, cursoService.listarCursos(null, null).size());
        assertEquals(1, cursoService.listarCursos("Dados", null).size());
        assertEquals(1, cursoService.listarCursos(null, NivelCompetencia.AVANCADO).size());
        assertEquals(1, cursoService.listarCursos("Dados", NivelCompetencia.AVANCADO).size());
    }

    @Test
    @DisplayName("Deve expor catálogo via CursoCatalogoPort e tratar curso não encontrado")
    void deveOperarCursoCatalogoPortEBuscarPorId() {
        Curso curso = new Curso("DevOps CI/CD", "Jenkins e Docker", "DevOps", NivelCompetencia.INTERMEDIARIO, 16, "ci,cd");
        curso.setId(3L);

        when(cursoRepository.findByAtivoTrue()).thenReturn(List.of(curso));
        when(cursoRepository.findByNivelRecomendadoAndAtivoTrue(NivelCompetencia.INTERMEDIARIO)).thenReturn(List.of(curso));
        when(cursoRepository.findById(3L)).thenReturn(Optional.of(curso));
        when(cursoRepository.findById(404L)).thenReturn(Optional.empty());

        List<CursoCatalogoPort.CursoCatalogoItem> ativos = cursoService.listarCursosAtivos();
        assertEquals(1, ativos.size());
        assertEquals("DevOps CI/CD", ativos.get(0).titulo());

        assertEquals(1, cursoService.buscarCursosPorNivel(NivelCompetencia.INTERMEDIARIO).size());
        assertEquals(3L, cursoService.buscarPorId(3L).getId());
        assertThrows(RecursoNaoEncontradoException.class, () -> cursoService.buscarPorId(404L));
    }
}
