package com.gabrielpelincel.attd_project.modules.competencias.dto;

public class ClassificarCompetenciaRequestDTO {

    private Long colaboradorId;
    private Double notaTecnica;
    private Integer anosExperiencia;
    private Integer projetosEntregues;
    private Integer cursosConcluidos;

    public ClassificarCompetenciaRequestDTO() {
    }

    public ClassificarCompetenciaRequestDTO(Long colaboradorId, Double notaTecnica,
                                            Integer anosExperiencia, Integer projetosEntregues,
                                            Integer cursosConcluidos) {
        this.colaboradorId = colaboradorId;
        this.notaTecnica = notaTecnica;
        this.anosExperiencia = anosExperiencia;
        this.projetosEntregues = projetosEntregues;
        this.cursosConcluidos = cursosConcluidos;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public Double getNotaTecnica() {
        return notaTecnica;
    }

    public void setNotaTecnica(Double notaTecnica) {
        this.notaTecnica = notaTecnica;
    }

    public Integer getAnosExperiencia() {
        return anosExperiencia;
    }

    public void setAnosExperiencia(Integer anosExperiencia) {
        this.anosExperiencia = anosExperiencia;
    }

    public Integer getProjetosEntregues() {
        return projetosEntregues;
    }

    public void setProjetosEntregues(Integer projetosEntregues) {
        this.projetosEntregues = projetosEntregues;
    }

    public Integer getCursosConcluidos() {
        return cursosConcluidos;
    }

    public void setCursosConcluidos(Integer cursosConcluidos) {
        this.cursosConcluidos = cursosConcluidos;
    }
}
