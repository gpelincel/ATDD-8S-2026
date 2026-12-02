package com.gabrielpelincel.attd_project.modules.competencias.port;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

/**
 * Porta Anti-Corrupção (ACL) para integração com o motor externo de Machine Learning em Python (RF02 / RNF04).
 * Garante evolução independente dos modelos e serviços de IA sem acoplar o domínio do Core.
 */
public interface ClassificadorCompetenciaMlPort {

    record DadosEntradaMl(
            Long colaboradorId,
            String cargo,
            double notaTecnica,
            int anosExperiencia,
            int projetosEntregues,
            int cursosConcluidos
    ) {}

    record ResultadoClassificacaoMl(
            NivelCompetencia nivel,
            double confianca,
            String versaoModelo,
            String origem
    ) {}

    ResultadoClassificacaoMl classificar(DadosEntradaMl entrada);
}
