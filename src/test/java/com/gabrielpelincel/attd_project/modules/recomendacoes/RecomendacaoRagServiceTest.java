package com.gabrielpelincel.attd_project.modules.recomendacoes;

import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.controller.RecomendacaoController;
import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.DocumentoInstitucional;
import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.RecomendacaoGerada;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.RecomendacaoResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.SolicitarRecomendacaoRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.port.MotorRagPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.repository.DocumentoInstitucionalRepository;
import com.gabrielpelincel.attd_project.modules.recomendacoes.repository.RecomendacaoGeradaRepository;
import com.gabrielpelincel.attd_project.modules.recomendacoes.service.RecomendacaoRagService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF03 / RNF03 - Testes de Serviço e Controller: RecomendacaoRagService")
class RecomendacaoRagServiceTest {

    @Mock
    private DocumentoInstitucionalRepository documentoRepository;

    @Mock
    private RecomendacaoGeradaRepository recomendacaoRepository;

    @Mock
    private ColaboradorPort colaboradorPort;

    @Mock
    private CursoCatalogoPort cursoCatalogoPort;

    @Mock
    private MotorRagPort motorRagPort;

    @InjectMocks
    private RecomendacaoRagService recomendacaoService;

    @Test
    @DisplayName("Deve cadastrar e validar documentos institucionais para base RAG")
    void deveCadastrarEValidarDocumentosInstitucionais() {
        assertThrows(IllegalArgumentException.class, () -> recomendacaoService.cadastrarDocumento(null));
        assertThrows(IllegalArgumentException.class, () -> recomendacaoService.cadastrarDocumento(
                new DocumentoInstitucionalRequestDTO("", "Cat", "Conteudo", null)));
        assertThrows(IllegalArgumentException.class, () -> recomendacaoService.cadastrarDocumento(
                new DocumentoInstitucionalRequestDTO("Titulo", " ", "Conteudo", null)));
        assertThrows(IllegalArgumentException.class, () -> recomendacaoService.cadastrarDocumento(
                new DocumentoInstitucionalRequestDTO("Titulo", "Cat", "", null)));

        when(documentoRepository.save(any(DocumentoInstitucional.class))).thenAnswer(inv -> {
            DocumentoInstitucional d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DocumentoInstitucionalResponseDTO salvo = recomendacaoService.cadastrarDocumento(
                new DocumentoInstitucionalRequestDTO("Manual PDI", "RH", "Trilhas de evolução", "pdi,carreira")
        );
        assertEquals(1L, salvo.getId());
        assertEquals("Manual PDI", salvo.getTitulo());
    }

    @Test
    @DisplayName("Deve gerar recomendação RAG enviando perfil anonimizado (RNF03) e persistindo histórico")
    void deveGerarRecomendacaoComAnonimizacaoPii() {
        when(colaboradorPort.buscarResumoPorId(3L)).thenReturn(
                new ColaboradorPort.ColaboradorResumo(
                        3L, "Nome Confidencial", "Analista ML", "IA", "Python", NivelCompetencia.INTERMEDIARIO, true
                )
        );
        when(cursoCatalogoPort.listarCursosAtivos()).thenReturn(List.of());
        when(documentoRepository.findByAtivoTrue()).thenReturn(List.of());

        when(motorRagPort.recomendarCursosComRag(any())).thenReturn(
                new MotorRagPort.ResultadoRag(
                        List.of(new MotorRagPort.ItemCursoRecomendado(9L, "RAG Avançado", 0.95, "Diretriz IA")),
                        List.of("Diretriz Institucional de Dados, Machine Learning e IA Responsável"),
                        "Síntese gerada",
                        "PYTHON_RAG_SERVICE"
                )
        );
        when(recomendacaoRepository.save(any(RecomendacaoGerada.class))).thenAnswer(inv -> {
            RecomendacaoGerada r = inv.getArgument(0);
            r.setId(77L);
            return r;
        });

        RecomendacaoResponseDTO resp = recomendacaoService.gerarRecomendacaoParaColaborador(
                3L, new SolicitarRecomendacaoRequestDTO("Contato pessoal joao@empresa.com e CPF 123.456.789-00 para evoluir em RAG")
        );

        ArgumentCaptor<MotorRagPort.ContextoRecomendacaoRag> captor =
                ArgumentCaptor.forClass(MotorRagPort.ContextoRecomendacaoRag.class);
        verify(motorRagPort).recomendarCursosComRag(captor.capture());

        assertEquals("COLAB#3", captor.getValue().codigoAnonimizadoColaborador());
        assertTrue(captor.getValue().objetivoAprendizagem().contains("[EMAIL_PROTEGIDO]"));
        assertTrue(captor.getValue().objetivoAprendizagem().contains("[CPF_PROTEGIDO]"));
        assertEquals(77L, resp.getRecomendacaoId());
        assertEquals(1, resp.getCursosRecomendados().size());
    }

    @Test
    @DisplayName("Controller de Recomendações deve delegar corretamente ao serviço")
    void deveOperarControllerDeRecomendacoes() {
        RecomendacaoRagService mockService = mock(RecomendacaoRagService.class);
        RecomendacaoController controller = new RecomendacaoController(mockService);

        when(mockService.cadastrarDocumento(any())).thenReturn(new DocumentoInstitucionalResponseDTO());
        when(mockService.listarDocumentosAtivos()).thenReturn(List.of());
        when(mockService.gerarRecomendacaoParaColaborador(eq(1L), any())).thenReturn(new RecomendacaoResponseDTO());
        when(mockService.listarHistoricoRecomendacoes(1L)).thenReturn(List.of());

        assertEquals(HttpStatus.CREATED, controller.cadastrarDocumento(new DocumentoInstitucionalRequestDTO()).getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarDocumentos().getStatusCode());
        assertEquals(HttpStatus.OK, controller.gerarRecomendacao(1L, null).getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarHistoricoRecomendacoes(1L).getStatusCode());
    }
}
