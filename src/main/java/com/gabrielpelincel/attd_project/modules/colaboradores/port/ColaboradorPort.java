package com.gabrielpelincel.attd_project.modules.colaboradores.port;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

/**
 * Contrato público de integração entre módulos (Monólito Modular).
 * Impede que outros módulos (Competências, Recomendações, Agentes) acoplem-se
 * diretamente às entidades JPA ou repositórios internos de Colaboradores.
 */
public interface ColaboradorPort {

    record ColaboradorResumo(
            Long id,
            String nome,
            String cargo,
            String departamento,
            String competenciasDeclaradas,
            NivelCompetencia nivelCompetencia,
            boolean autorizacaoAgenteIa
    ) {}

    ColaboradorResumo buscarResumoPorId(Long colaboradorId);

    void atualizarNivelCompetencia(Long colaboradorId, NivelCompetencia novoNivel);

    void atualizarAutorizacaoAgenteIa(Long colaboradorId, boolean autorizado);
}
