package com.gabrielpelincel.attd_project.modules.recomendacoes.dto;

import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.RecomendacaoGerada;
import com.gabrielpelincel.attd_project.modules.recomendacoes.port.MotorRagPort;

import java.time.LocalDateTime;
import java.util.List;

public class RecomendacaoResponseDTO {

    private Long recomendacaoId;
    private Long colaboradorId;
    private String objetivoAprendizagem;
    private List<MotorRagPort.ItemCursoRecomendado> cursosRecomendados;
    private List<String> fontesInstitucionaisCitadas;
    private String sinteseOrientadora;
    private String origemMotor;
    private LocalDateTime geradoEm;

    public RecomendacaoResponseDTO() {
    }

    public RecomendacaoResponseDTO(RecomendacaoGerada entidade,
                                   List<MotorRagPort.ItemCursoRecomendado> cursosRecomendados,
                                   List<String> fontesInstitucionaisCitadas) {
        this.recomendacaoId = entidade.getId();
        this.colaboradorId = entidade.getColaboradorId();
        this.objetivoAprendizagem = entidade.getObjetivoAprendizagem();
        this.cursosRecomendados = cursosRecomendados;
        this.fontesInstitucionaisCitadas = fontesInstitucionaisCitadas;
        this.sinteseOrientadora = entidade.getSinteseOrientadora();
        this.origemMotor = entidade.getOrigemMotor();
        this.geradoEm = entidade.getGeradoEm();
    }

    public Long getRecomendacaoId() {
        return recomendacaoId;
    }

    public void setRecomendacaoId(Long recomendacaoId) {
        this.recomendacaoId = recomendacaoId;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public String getObjetivoAprendizagem() {
        return objetivoAprendizagem;
    }

    public void setObjetivoAprendizagem(String objetivoAprendizagem) {
        this.objetivoAprendizagem = objetivoAprendizagem;
    }

    public List<MotorRagPort.ItemCursoRecomendado> getCursosRecomendados() {
        return cursosRecomendados;
    }

    public void setCursosRecomendados(List<MotorRagPort.ItemCursoRecomendado> cursosRecomendados) {
        this.cursosRecomendados = cursosRecomendados;
    }

    public List<String> getFontesInstitucionaisCitadas() {
        return fontesInstitucionaisCitadas;
    }

    public void setFontesInstitucionaisCitadas(List<String> fontesInstitucionaisCitadas) {
        this.fontesInstitucionaisCitadas = fontesInstitucionaisCitadas;
    }

    public String getSinteseOrientadora() {
        return sinteseOrientadora;
    }

    public void setSinteseOrientadora(String sinteseOrientadora) {
        this.sinteseOrientadora = sinteseOrientadora;
    }

    public String getOrigemMotor() {
        return origemMotor;
    }

    public void setOrigemMotor(String origemMotor) {
        this.origemMotor = origemMotor;
    }

    public LocalDateTime getGeradoEm() {
        return geradoEm;
    }

    public void setGeradoEm(LocalDateTime geradoEm) {
        this.geradoEm = geradoEm;
    }
}
