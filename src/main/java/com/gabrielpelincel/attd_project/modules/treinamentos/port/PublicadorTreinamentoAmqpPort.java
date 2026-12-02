package com.gabrielpelincel.attd_project.modules.treinamentos.port;

/**
 * Porta Anti-Corrupção para publicação assíncrona de jobs de treinamento no broker (RF05 / RNF02).
 */
public interface PublicadorTreinamentoAmqpPort {

    record ComandoTreinamentoMl(
            String protocolo,
            String tipoModelo,
            String datasetReferencia
    ) {}

    void publicarSolicitacaoTreinamento(ComandoTreinamentoMl comando);
}
