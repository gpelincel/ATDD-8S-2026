package com.gabrielpelincel.attd_project.modules.recomendacoes.dto;

public class SolicitarRecomendacaoRequestDTO {

    private String objetivoAprendizagem;

    public SolicitarRecomendacaoRequestDTO() {
    }

    public SolicitarRecomendacaoRequestDTO(String objetivoAprendizagem) {
        this.objetivoAprendizagem = objetivoAprendizagem;
    }

    public String getObjetivoAprendizagem() {
        return objetivoAprendizagem;
    }

    public void setObjetivoAprendizagem(String objetivoAprendizagem) {
        this.objetivoAprendizagem = objetivoAprendizagem;
    }
}
