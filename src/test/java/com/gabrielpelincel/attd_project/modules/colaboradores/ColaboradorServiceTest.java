package com.gabrielpelincel.attd_project.modules.colaboradores;

import com.gabrielpelincel.attd_project.modules.colaboradores.domain.Colaborador;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.colaboradores.repository.ColaboradorRepository;
import com.gabrielpelincel.attd_project.modules.colaboradores.service.ColaboradorService;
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
@DisplayName("RF01 - Testes de Serviço: ColaboradorService")
class ColaboradorServiceTest {

    @Mock
    private ColaboradorRepository colaboradorRepository;

    @InjectMocks
    private ColaboradorService colaboradorService;

    @Test
    @DisplayName("Deve cadastrar colaborador com sucesso normalizando e-mail e aplicando defaults")
    void deveCadastrarColaboradorComSucesso() {
        ColaboradorRequestDTO request = new ColaboradorRequestDTO(
                "Ana Silva", "Ana.Silva@Empresa.com ", "Engenheira de Software", "TI", "Java, Spring", true
        );

        when(colaboradorRepository.findByEmailIgnoreCase("ana.silva@empresa.com")).thenReturn(Optional.empty());
        when(colaboradorRepository.save(any(Colaborador.class))).thenAnswer(inv -> {
            Colaborador c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        ColaboradorResponseDTO response = colaboradorService.cadastrarColaborador(request);

        assertEquals(10L, response.getId());
        assertEquals("Ana Silva", response.getNome());
        assertEquals("ana.silva@empresa.com", response.getEmail());
        assertEquals(NivelCompetencia.NAO_AVALIADO, response.getNivelCompetencia());
        assertTrue(response.isAutorizacaoAgenteIa());
        verify(colaboradorRepository).save(any(Colaborador.class));
    }

    @Test
    @DisplayName("Deve impedir cadastro de colaborador com e-mail duplicado")
    void deveImpedirEmailDuplicado() {
        ColaboradorRequestDTO request = new ColaboradorRequestDTO(
                "Carlos", "carlos@empresa.com", "Analista", null, null, false
        );
        when(colaboradorRepository.findByEmailIgnoreCase("carlos@empresa.com"))
                .thenReturn(Optional.of(new Colaborador()));

        assertThrows(IllegalArgumentException.class, () -> colaboradorService.cadastrarColaborador(request));
        verify(colaboradorRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve validar campos obrigatórios no cadastro de colaborador")
    void deveValidarCamposObrigatorios() {
        assertThrows(IllegalArgumentException.class, () -> colaboradorService.cadastrarColaborador(null));
        assertThrows(IllegalArgumentException.class, () -> colaboradorService.cadastrarColaborador(
                new ColaboradorRequestDTO("", "a@b.com", "Dev", null, null, null)));
        assertThrows(IllegalArgumentException.class, () -> colaboradorService.cadastrarColaborador(
                new ColaboradorRequestDTO("João", "email-invalido", "Dev", null, null, null)));
        assertThrows(IllegalArgumentException.class, () -> colaboradorService.cadastrarColaborador(
                new ColaboradorRequestDTO("João", "joao@b.com", " ", null, null, null)));
    }

    @Test
    @DisplayName("Deve listar todos os colaboradores ou filtrar por departamento")
    void deveListarColaboradoresComESemFiltro() {
        Colaborador colab = new Colaborador("Marina", "marina@empresa.com", "QA", "Qualidade", "Testes");
        colab.setId(1L);

        when(colaboradorRepository.findAll()).thenReturn(List.of(colab));
        when(colaboradorRepository.findByDepartamentoIgnoreCase("Qualidade")).thenReturn(List.of(colab));

        assertEquals(1, colaboradorService.listarColaboradores(null).size());
        assertEquals(1, colaboradorService.listarColaboradores("  ").size());
        assertEquals(1, colaboradorService.listarColaboradores("Qualidade").size());
    }

    @Test
    @DisplayName("Deve consultar resumo via ColaboradorPort e atualizar nível de competência")
    void deveOperarContratoColaboradorPort() {
        Colaborador colab = new Colaborador("Pedro", "pedro@empresa.com", "DevOps", "Infra", "Docker");
        colab.setId(5L);
        when(colaboradorRepository.findById(5L)).thenReturn(Optional.of(colab));

        ColaboradorPort.ColaboradorResumo resumo = colaboradorService.buscarResumoPorId(5L);
        assertEquals(5L, resumo.id());
        assertEquals(NivelCompetencia.NAO_AVALIADO, resumo.nivelCompetencia());

        colaboradorService.atualizarNivelCompetencia(5L, NivelCompetencia.AVANCADO);
        assertEquals(NivelCompetencia.AVANCADO, colab.getNivelCompetencia());
        verify(colaboradorRepository).save(colab);

        assertThrows(IllegalArgumentException.class, () -> colab.atualizarNivelCompetencia(null));
    }

    @Test
    @DisplayName("Deve lançar RecursoNaoEncontradoException ao buscar colaborador inexistente")
    void deveLancarExcecaoQuandoNaoEncontrado() {
        when(colaboradorRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> colaboradorService.buscarPorId(999L));
    }
}
