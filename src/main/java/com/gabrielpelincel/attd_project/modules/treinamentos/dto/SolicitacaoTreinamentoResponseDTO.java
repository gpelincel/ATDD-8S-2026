package com.gabrielpelincel.attd_project.modules.treinamentos.dto;

import com.gabrielpelincel.attd_project.modules.treinamentos.domain.SolicitacaoTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.domain.StatusTreinamento;

import java.time.LocalDateTime;

public class SolicitacaoTreinamentoResponseDTO {

    private Long id;
    private String protocolo;
    private Long solicitanteId;
    private String tipoModelo;
    private String datasetReferencia;
    private StatusTreinamento status;
    private int percentualProgresso;
    private String mensagemAndamento;
    private String versaoModeloGerada;
    private Double acuraciaObtida;
    private int tentativasPublicacao;
    private LocalDateTime solicitadoEm;
    private LocalDateTime atualizadoEm;
    private LocalDateTime concluidoEm;

    public SolicitacaoTreinamentoResponseDTO() {
    }

    public SolicitacaoTreinamentoResponseDTO(SolicitacaoTreinamento entidade) {
        this.id = entidade.getId();
        this.protocolo = entidade.getProtocolo();
        this.solicitanteId = entidade.getSolicitanteId();
        this.tipoModelo = entidade.getTipoModelo();
        this.datasetReferencia = entidade.getDatasetReferencia();
        this.status = entidade.getStatus();
        this.percentualProgresso = entidade.getPercentualProgresso();
        this.mensagemAndamento = entidade.getMensagemAndamento();
        this.versaoModeloGerada = entidade.getVersaoModeloGerada();
        this.acuraciaObtida = entidade.getAcuraciaObtida();
        this.tentativasPublicacao = entidade.getTentativasPublicacao();
        this.solicitadoEm = entidade.getSolicitadoEm();
        this.atualizadoEm = entidade.getAtualizadoEm();
        this.concluidoEm = entidade.getConcluidoEm();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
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

    public StatusTreinamento getStatus() {
        return status;
    }

    public void setStatus(StatusTreinamento status) {
        this.status = status;
    }

    public int getPercentualProgresso() {
        return percentualProgresso;
    }

    public void setPercentualProgresso(int percentualProgresso) {
        this.percentualProgresso = percentualProgresso;
    }

    public String getMensagemAndamento() {
        return mensagemAndamento;
    }

    public void setMensagemAndamento(String mensagemAndamento) {
        this.mensagemAndamento = mensagemAndamento;
    }

    public String getVersaoModeloGerada() {
        return versaoModeloGerada;
    }

    public void setVersaoModeloGerada(String versaoModeloGerada) {
        this.versaoModeloGerada = versaoModeloGerada;
    }

    public Double getAcuraciaObtida() {
        return acuraciaObtida;
    }

    public void setAcuraciaObtida(Double acuraciaObtida) {
        this.acuraciaObtida = acuraciaObtida;
    }

    public int getTentativasPublicacao() {
        return tentativasPublicacao;
    }

    public void setTentativasPublicacao(int tentativasPublicacao) {
        this.tentativasPublicacao = tentativasPublicacao;
    }

    public LocalDateTime getSolicitadoEm() {
        return solicitadoEm;
    }

    public void setSolicitadoEm(LocalDateTime solicitadoEm) {
        this.solicitadoEm = solicitadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public LocalDateTime getConcluidoEm() {
        return concluidoEm;
    }

    public void setConcluidoEm(LocalDateTime concluidoEm) {
        this.concluidoEm = concluidoEm;
    }
}
