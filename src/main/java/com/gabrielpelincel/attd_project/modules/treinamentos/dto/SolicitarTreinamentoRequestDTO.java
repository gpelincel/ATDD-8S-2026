package com.gabrielpelincel.attd_project.modules.treinamentos.dto;

public class SolicitarTreinamentoRequestDTO {

    private Long solicitanteId;
    private String tipoModelo;
    private String datasetReferencia;

    public SolicitarTreinamentoRequestDTO() {
    }

    public SolicitarTreinamentoRequestDTO(Long solicitanteId, String tipoModelo, String datasetReferencia) {
        this.solicitanteId = solicitanteId;
        this.tipoModelo = tipoModelo;
        this.datasetReferencia = datasetReferencia;
    }

    public Long getSolicitanteId() {
        return solicitanteId;
    }

    public void setSolicitanteId(Long solicitanteId) {
        this.solicitanteId = solicitanteId;
    }

    public String getTipoModelo() {
        return tipoModelo;
    }

    public void setTipoModelo(String tipoModelo) {
        this.tipoModelo = tipoModelo;
    }

    public String getDatasetReferencia() {
        return datasetReferencia;
    }

    public void setDatasetReferencia(String datasetReferencia) {
        this.datasetReferencia = datasetReferencia;
    }
}
