package com.gabrielpelincel.attd_project.modules.agentes.port;

import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

import java.util.List;

/**
 * Porta Anti-Corrupção (ACL) para o Orquestrador de Agentes de IA em Python (RF04 / RNF03 / RNF04).
 */
public interface OrquestradorAgenteIaPort {

    record ContextoAgenteSeguro(
            String pseudonimoColaborador,
            String cargo,
            NivelCompetencia nivelAtual,
            String objetivoSanitizado,
            int disponibilidadeSemanalHoras,
            List<String> ferramentasPermitidas,
            List<CursoCatalogoPort.CursoCatalogoItem> cursosPermitidosParaConsulta
    ) {}

    record ResultadoCoordenacaoAgente(
            String planoOrientacao,
            List<String> marcosAcompanhamento,
            List<String> ferramentasExecutadas,
            String origem
    ) {}

    ResultadoCoordenacaoAgente coordenarOrientacaoEAcompanhamento(ContextoAgenteSeguro contexto);
}
