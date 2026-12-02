package com.gabrielpelincel.attd_project.modules.treinamentos.domain;

/**
 * Estados do ciclo de vida assíncrono de uma solicitação de treinamento de modelo ML (RF05 / RNF02).
 */
public enum StatusTreinamento {
    ACEITO_CONTINGENCIA,
    ENFILEIRADO,
    EM_PROCESSAMENTO,
    CONCLUIDO,
    FALHA
}
