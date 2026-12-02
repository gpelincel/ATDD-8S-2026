package com.gabrielpelincel.attd_project.modules.treinamentos.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Treinamentos (RF05 / RNF02): Entidade de controle e rastreamento de solicitações
 * de treinamento de modelos de Machine Learning.
 */
@Entity
@Table(
        name = "solicitacao_treinamento",
        indexes = {
                @Index(name = "idx_treinamento_protocolo", columnList = "protocolo", unique = true),
                @Index(name = "idx_treinamento_status", columnList = "status")
        }
)
public class SolicitacaoTreinamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String protocolo;

    private Long solicitanteId;

    @Column(nullable = false)
    private String tipoModelo;

    private String datasetReferencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTreinamento status;

    @Column(nullable = false)
    private int percentualProgresso;

    @Column(nullable = false, length = 1000)
    private String mensagemAndamento;

    private String versaoModeloGerada;

    private Double acuraciaObtida;

    @Column(nullable = false)
    private int tentativasPublicacao;

    @Column(nullable = false)
    private LocalDateTime solicitadoEm;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    private LocalDateTime concluidoEm;

    public SolicitacaoTreinamento() {
        LocalDateTime agora = LocalDateTime.now();
        this.solicitadoEm = agora;
        this.atualizadoEm = agora;
        this.status = StatusTreinamento.ACEITO_CONTINGENCIA;
        this.percentualProgresso = 0;
        this.tentativasPublicacao = 0;
        this.mensagemAndamento = "Solicitação registrada.";
    }

    public SolicitacaoTreinamento(String protocolo, Long solicitanteId, String tipoModelo, String datasetReferencia) {
        this();
        this.protocolo = protocolo;
        this.solicitanteId = solicitanteId;
        this.tipoModelo = tipoModelo;
        this.datasetReferencia = datasetReferencia;
    }

    public void marcarComoEnfileirado() {
        this.status = StatusTreinamento.ENFILEIRADO;
        this.percentualProgresso = Math.max(this.percentualProgresso, 10);
        this.tentativasPublicacao++;
        this.mensagemAndamento = "Solicitação publicada na fila durável RabbitMQ aguardando worker de ML.";
        this.atualizadoEm = LocalDateTime.now();
    }

    public void registrarContingenciaIndisponibilidade() {
        this.status = StatusTreinamento.ACEITO_CONTINGENCIA;
        this.percentualProgresso = 5;
        this.tentativasPublicacao++;
        this.mensagemAndamento = "Serviço/mensageria de ML temporariamente indisponível (RNF02). "
                + "Solicitação aceita em contingência segura e aguarda despacho automático.";
        this.atualizadoEm = LocalDateTime.now();
    }

    public void atualizarAndamento(StatusTreinamento novoStatus, int progresso, String mensagem,
                                   String versaoModelo, Double acuracia) {
        this.status = novoStatus;
        this.percentualProgresso = Math.max(0, Math.min(100, progresso));
        if (mensagem != null && !mensagem.isBlank()) {
            this.mensagemAndamento = mensagem;
        }
        if (versaoModelo != null && !versaoModelo.isBlank()) {
            this.versaoModeloGerada = versaoModelo;
        }
        if (acuracia != null) {
            this.acuraciaObtida = acuracia;
        }
        LocalDateTime agora = LocalDateTime.now();
        this.atualizadoEm = agora;
        if (novoStatus == StatusTreinamento.CONCLUIDO || novoStatus == StatusTreinamento.FALHA) {
            this.concluidoEm = agora;
        }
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
