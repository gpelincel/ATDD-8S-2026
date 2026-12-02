package com.gabrielpelincel.attd_project.modules.cursos.port;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

import java.util.List;

/**
 * Contrato público de consulta ao catálogo de cursos para desacoplamento entre módulos
 * (ex.: usado pelos módulos de Recomendações/RAG e Agentes sem acesso direto a entidades JPA).
 */
public interface CursoCatalogoPort {

    record CursoCatalogoItem(
            Long id,
            String titulo,
            String descricao,
            String trilha,
            NivelCompetencia nivelRecomendado,
            int cargaHorariaHoras,
            String tags
    ) {}

    List<CursoCatalogoItem> listarCursosAtivos();

    List<CursoCatalogoItem> buscarCursosPorNivel(NivelCompetencia nivel);
}
