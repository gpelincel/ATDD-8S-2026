package com.gabrielpelincel.attd_project.modules.agentes.dto;

import java.util.List;

public class SolicitarOrientacaoAgenteRequestDTO {

    private Long colaboradorId;
    private Boolean autorizacaoConfirmada;
    private String objetivoOrientacao;
    private Integer disponibilidadeSemanalHoras;
    private List<String> ferramentasSolicitadas;

    public SolicitarOrientacaoAgenteRequestDTO() {
    }

    public SolicitarOrientacaoAgenteRequestDTO(Long colaboradorId, Boolean autorizacaoConfirmada,
                                               String objetivoOrientacao, Integer disponibilidadeSemanalHoras,
                                               List<String> ferramentasSolicitadas) {
        this.colaboradorId = colaboradorId;
        this.autorizacaoConfirmada = autorizacaoConfirmada;
        this.objetivoOrientacao = objetivoOrientacao;
        this.disponibilidadeSemanalHoras = disponibilidadeSemanalHoras;
        this.ferramentasSolicitadas = ferramentasSolicitadas;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public Boolean getAutorizacaoConfirmada() {
        return autorizacaoConfirmada;
    }

    public void setAutorizacaoConfirmada(Boolean autorizacaoConfirmada) {
        this.autorizacaoConfirmada = autorizacaoConfirmada;
    }

    public String getObjetivoOrientacao() {
        return objetivoOrientacao;
    }

    public void setObjetivoOrientacao(String objetivoOrientacao) {
        this.objetivoOrientacao = objetivoOrientacao;
    }

    public Integer getDisponibilidadeSemanalHoras() {
        return disponibilidadeSemanalHoras;
    }

    public void setDisponibilidadeSemanalHoras(Integer disponibilidadeSemanalHoras) {
        this.disponibilidadeSemanalHoras = disponibilidadeSemanalHoras;
    }

    public List<String> getFerramentasSolicitadas() {
        return ferramentasSolicitadas;
    }

    public void setFerramentasSolicitadas(List<String> ferramentasSolicitadas) {
        this.ferramentasSolicitadas = ferramentasSolicitadas;
    }
}
