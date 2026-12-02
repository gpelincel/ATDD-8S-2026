package com.gabrielpelincel.attd_project.modules.agentes.dto;

import com.gabrielpelincel.attd_project.modules.agentes.domain.SessaoOrientacaoAgente;

import java.time.LocalDateTime;
import java.util.List;

public class SessaoOrientacaoAgenteResponseDTO {

    private Long sessaoId;
    private Long colaboradorId;
    private String objetivoSanitizado;
    private List<String> ferramentasAutorizadas;
    private List<String> ferramentasExecutadas;
    private String planoOrientacao;
    private List<String> marcosAcompanhamento;
    private boolean dadosPessoaisMascarados;
    private String origemAgente;
    private LocalDateTime criadoEm;

    public SessaoOrientacaoAgenteResponseDTO() {
    }

    public SessaoOrientacaoAgenteResponseDTO(SessaoOrientacaoAgente sessao,
                                             List<String> ferramentasAutorizadas,
                                             List<String> ferramentasExecutadas,
                                             List<String> marcosAcompanhamento) {
        this.sessaoId = sessao.getId();
        this.colaboradorId = sessao.getColaboradorId();
        this.objetivoSanitizado = sessao.getObjetivoSanitizado();
        this.ferramentasAutorizadas = ferramentasAutorizadas;
        this.ferramentasExecutadas = ferramentasExecutadas;
        this.planoOrientacao = sessao.getPlanoOrientacao();
        this.marcosAcompanhamento = marcosAcompanhamento;
        this.dadosPessoaisMascarados = sessao.isDadosPessoaisMascarados();
        this.origemAgente = sessao.getOrigemAgente();
        this.criadoEm = sessao.getCriadoEm();
    }

    public Long getSessaoId() {
        return sessaoId;
    }

    public void setSessaoId(Long sessaoId) {
        this.sessaoId = sessaoId;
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

    public List<String> getFerramentasAutorizadas() {
        return ferramentasAutorizadas;
    }

    public void setFerramentasAutorizadas(List<String> ferramentasAutorizadas) {
        this.ferramentasAutorizadas = ferramentasAutorizadas;
    }

    public List<String> getFerramentasExecutadas() {
        return ferramentasExecutadas;
    }

    public void setFerramentasExecutadas(List<String> ferramentasExecutadas) {
        this.ferramentasExecutadas = ferramentasExecutadas;
    }

    public String getPlanoOrientacao() {
        return planoOrientacao;
    }

    public void setPlanoOrientacao(String planoOrientacao) {
        this.planoOrientacao = planoOrientacao;
    }

    public List<String> getMarcosAcompanhamento() {
        return marcosAcompanhamento;
    }

    public void setMarcosAcompanhamento(List<String> marcosAcompanhamento) {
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
