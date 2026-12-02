package com.gabrielpelincel.attd_project.modules.cursos.dto;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

public class CursoRequestDTO {

    private String titulo;
    private String descricao;
    private String trilha;
    private NivelCompetencia nivelRecomendado;
    private Integer cargaHorariaHoras;
    private String tags;

    public CursoRequestDTO() {
    }

    public CursoRequestDTO(String titulo, String descricao, String trilha,
                           NivelCompetencia nivelRecomendado, Integer cargaHorariaHoras, String tags) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.trilha = trilha;
        this.nivelRecomendado = nivelRecomendado;
        this.cargaHorariaHoras = cargaHorariaHoras;
        this.tags = tags;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getTrilha() {
        return trilha;
    }

    public void setTrilha(String trilha) {
        this.trilha = trilha;
    }

    public NivelCompetencia getNivelRecomendado() {
        return nivelRecomendado;
    }

    public void setNivelRecomendado(NivelCompetencia nivelRecomendado) {
        this.nivelRecomendado = nivelRecomendado;
    }

    public Integer getCargaHorariaHoras() {
        return cargaHorariaHoras;
    }

    public void setCargaHorariaHoras(Integer cargaHorariaHoras) {
        this.cargaHorariaHoras = cargaHorariaHoras;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }
}
