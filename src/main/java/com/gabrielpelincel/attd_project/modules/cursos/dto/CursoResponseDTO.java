package com.gabrielpelincel.attd_project.modules.cursos.dto;

import com.gabrielpelincel.attd_project.modules.cursos.domain.Curso;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

public class CursoResponseDTO {

    private Long id;
    private String titulo;
    private String descricao;
    private String trilha;
    private NivelCompetencia nivelRecomendado;
    private int cargaHorariaHoras;
    private String tags;
    private boolean ativo;

    public CursoResponseDTO() {
    }

    public CursoResponseDTO(Curso curso) {
        this.id = curso.getId();
        this.titulo = curso.getTitulo();
        this.descricao = curso.getDescricao();
        this.trilha = curso.getTrilha();
        this.nivelRecomendado = curso.getNivelRecomendado();
        this.cargaHorariaHoras = curso.getCargaHorariaHoras();
        this.tags = curso.getTags();
        this.ativo = curso.isAtivo();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public int getCargaHorariaHoras() {
        return cargaHorariaHoras;
    }

    public void setCargaHorariaHoras(int cargaHorariaHoras) {
        this.cargaHorariaHoras = cargaHorariaHoras;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
