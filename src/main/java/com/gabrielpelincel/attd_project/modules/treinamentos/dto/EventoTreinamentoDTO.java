package com.gabrielpelincel.attd_project.modules.treinamentos.dto;

public class EventoTreinamentoDTO {

    private String protocolo;
    private String status;
    private Integer percentualProgresso;
    private String mensagem;
    private String versaoModelo;
    private Double acuracia;

    public EventoTreinamentoDTO() {
    }

    public EventoTreinamentoDTO(String protocolo, String status, Integer percentualProgresso,
                                String mensagem, String versaoModelo, Double acuracia) {
        this.protocolo = protocolo;
        this.status = status;
        this.percentualProgresso = percentualProgresso;
        this.mensagem = mensagem;
        this.versaoModelo = versaoModelo;
        this.acuracia = acuracia;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getPercentualProgresso() {
        return percentualProgresso;
    }

    public void setPercentualProgresso(Integer percentualProgresso) {
        this.percentualProgresso = percentualProgresso;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getVersaoModelo() {
        return versaoModelo;
    }

    public void setVersaoModelo(String versaoModelo) {
        this.versaoModelo = versaoModelo;
    }

    public Double getAcuracia() {
        return acuracia;
    }

    public void setAcuracia(Double acuracia) {
        this.acuracia = acuracia;
    }
}
