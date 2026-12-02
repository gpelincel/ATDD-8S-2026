package com.gabrielpelincel.attd_project.modules.agentes.domain;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Catálogo controlado de ferramentas governadas pelo Policy Enforcement Point dos Agentes (RNF03).
 */
public enum FerramentaAgente {

    CONSULTAR_CATALOGO_CURSOS(true),
    MONTAR_PLANO_ESTUDOS(true),
    AGENDAR_CHECKIN_EVOLUCAO(true),
    ANALISAR_PROGRESSO_COMPETENCIA(true),

    // Ferramentas sensíveis explicitamente bloqueadas para agentes de IA (RNF03)
    EXPORTAR_DADOS_PESSOAIS(false),
    ACESSAR_OUTROS_COLABORADORES(false),
    ALTERAR_DADOS_CADASTRAIS(false);

    private final boolean permitidaParaAgente;

    FerramentaAgente(boolean permitidaParaAgente) {
        this.permitidaParaAgente = permitidaParaAgente;
    }

    public boolean isPermitidaParaAgente() {
        return permitidaParaAgente;
    }

    public static Set<String> nomesFerramentasPermitidas() {
        return Arrays.stream(values())
                .filter(FerramentaAgente::isPermitidaParaAgente)
                .map(Enum::name)
                .collect(Collectors.toUnmodifiableSet());
    }
}
