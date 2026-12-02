package com.gabrielpelincel.attd_project.modules.competencias;

import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.service.ColaboradorService;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificacaoCompetenciaResponseDTO;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificarCompetenciaRequestDTO;
import com.gabrielpelincel.attd_project.modules.competencias.service.CompetenciaService;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoResponseDTO;
import com.gabrielpelincel.attd_project.modules.cursos.service.CursoService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "ai.service.base-url=http://127.0.0.1:59999",
        "ai.service.connect-timeout-ms=100",
        "ai.service.read-timeout-ms=150"
})
@DisplayName("Integração Rodada 1: RF01 + RF02 + RNF01 (SLA Concorrência/Cache) + RNF04 (Resiliência IA)")
class Rodada1IntegracaoTest {

    @Autowired
    private ColaboradorService colaboradorService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private CompetenciaService competenciaService;

    @Test
    @DisplayName("Deve cadastrar colaborador e curso (RF01), classificar via ML resiliente (RF02/RNF04) e responder 300 consultas concorrentes em < 2s p95 (RNF01)")
    void deveExecutarFluxoCompletoRodada1ComCargaConcorrente() throws Exception {
        // RF01: Cadastro e consulta de colaborador e curso
        ColaboradorResponseDTO colaborador = colaboradorService.cadastrarColaborador(
                new ColaboradorRequestDTO(
                        "Mariana Costa",
                        "mariana.costa@corporativo.com",
                        "Engenheira de Dados",
                        "Dados & IA",
                        "Python, SQL, Spark",
                        true
                )
        );
        assertNotNull(colaborador.getId());
        assertEquals(NivelCompetencia.NAO_AVALIADO, colaborador.getNivelCompetencia());

        CursoResponseDTO curso = cursoService.cadastrarCurso(
                new CursoRequestDTO(
                        "Machine Learning em Produção (MLOps)",
                        "Pipeline de modelos, versionamento e monitoramento",
                        "Dados & IA",
                        NivelCompetencia.AVANCADO,
                        32,
                        "mlops,python,docker"
                )
        );
        assertNotNull(curso.getId());
        assertFalse(cursoService.listarCursos("Dados & IA", NivelCompetencia.AVANCADO).isEmpty());

        // RF02 + RNF04: Classificação opera mesmo com serviço Python externo desligado no teste (fallback resiliente)
        ClassificacaoCompetenciaResponseDTO classificacao = competenciaService.classificarCompetencia(
                new ClassificarCompetenciaRequestDTO(colaborador.getId(), 85.0, 6, 7, 8)
        );
        assertEquals(NivelCompetencia.AVANCADO, classificacao.getNivelCompetencia());
        assertEquals(NivelCompetencia.AVANCADO,
                colaboradorService.buscarPorId(colaborador.getId()).getNivelCompetencia());

        // RNF01: Simulação de 300 consultas simultâneas de classificação validando p95 <= 2000 ms
        int usuariosSimultaneos = 300;
        ExecutorService pool = Executors.newFixedThreadPool(32);
        List<Callable<Long>> tarefas = new ArrayList<>();

        for (int i = 0; i < usuariosSimultaneos; i++) {
            tarefas.add(() -> {
                long t0 = System.nanoTime();
                ClassificacaoCompetenciaResponseDTO res =
                        competenciaService.consultarClassificacaoAtual(colaborador.getId());
                assertEquals(NivelCompetencia.AVANCADO, res.getNivelCompetencia());
                return (System.nanoTime() - t0) / 1_000_000L;
            });
        }

        List<Future<Long>> resultados = pool.invokeAll(tarefas);
        pool.shutdown();

        List<Long> latenciasMs = new ArrayList<>();
        for (Future<Long> f : resultados) {
            latenciasMs.add(f.get());
        }
        Collections.sort(latenciasMs);
        long p95Ms = latenciasMs.get((int) Math.ceil(usuariosSimultaneos * 0.95) - 1);

        assertTrue(p95Ms <= 2000L, "O percentil 95 (" + p95Ms + " ms) deve ser <= 2000 ms (RNF01)");
    }
}
