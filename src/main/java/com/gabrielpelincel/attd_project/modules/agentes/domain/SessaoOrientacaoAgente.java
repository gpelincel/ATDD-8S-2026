package com.gabrielpelincel.attd_project.modules.agentes.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Agentes (RF04 / RNF03): Registro auditável de sessão de orientação e acompanhamento
 * coordenada por Agentes de IA mediante autorização explícita do colaborador.
 */
@Entity
@Table(name = "sessao_orientacao_agente")
public class SessaoOrientacaoAgente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long colaboradorId;

    @Column(nullable = false, length = 1000)
    private String objetivoSanitizado;

    @Column(nullable = false, length = 500)
    private String ferramentasAutorizadas;

    @Column(nullable = false, length = 500)
    private String ferramentasExecutadas;

    @Column(nullable = false, length = 2500)
    private String planoOrientacao;

    @Column(nullable = false, length = 1500)
    private String marcosAcompanhamento;

    @Column(nullable = false)
    private boolean dadosPessoaisMascarados;

    @Column(nullable = false)
    private String origemAgente;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public SessaoOrientacaoAgente() {
        this.criadoEm = LocalDateTime.now();
    }

    public SessaoOrientacaoAgente(Long colaboradorId, String objetivoSanitizado,
                                  String ferramentasAutorizadas, String ferramentasExecutadas,
                                  String planoOrientacao, String marcosAcompanhamento,
                                  boolean dadosPessoaisMascarados, String origemAgente) {
        this();
        this.colaboradorId = colaboradorId;
        this.objetivoSanitizado = objetivoSanitizado;
        this.ferramentasAutorizadas = ferramentasAutorizadas;
        this.ferramentasExecutadas = ferramentasExecutadas;
        this.planoOrientacao = planoOrientacao;
        this.marcosAcompanhamento = marcosAcompanhamento;
        this.dadosPessoaisMascarados = dadosPessoaisMascarados;
        this.origemAgente = origemAgente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public String getObjetivoSanitizado() {
        return objetivoSanitizado;
    }

    public void setObjetivoSanitizado(String objetivoSanitizado) {
        this.objetivoSanitizado = objetivoSanitizado;
    }

    public String getFerramentasAutorizadas() {
        return ferramentasAutorizadas;
    }

    public void setFerramentasAutorizadas(String ferramentasAutorizadas) {
        this.ferramentasAutorizadas = ferramentasAutorizadas;
    }

    public String getFerramentasExecutadas() {
        return ferramentasExecutadas;
    }

    public void setFerramentasExecutadas(String ferramentasExecutadas) {
        this.ferramentasExecutadas = ferramentasExecutadas;
    }

    public String getPlanoOrientacao() {
        return planoOrientacao;
    }

    public void setPlanoOrientacao(String planoOrientacao) {
        this.planoOrientacao = planoOrientacao;
    }

    public String getMarcosAcompanhamento() {
        return marcosAcompanhamento;
    }

    public void setMarcosAcompanhamento(String marcosAcompanhamento) {
        this.marcosAcompanhamento = marcosAcompanhamento;
    }

    public boolean isDadosPessoaisMascarados() {
        return dadosPessoaisMascarados;
    }

    public void setDadosPessoaisMascarados(boolean dadosPessoaisMascarados) {
        this.dadosPessoaisMascarados = dadosPessoaisMascarados;
    }

    public String getOrigemAgente() {
        return origemAgente;
    }

    public void setOrigemAgente(String origemAgente) {
        this.origemAgente = origemAgente;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }
}
