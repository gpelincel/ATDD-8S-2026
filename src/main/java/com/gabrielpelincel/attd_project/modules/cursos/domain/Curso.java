package com.gabrielpelincel.attd_project.modules.cursos.domain;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import jakarta.persistence.*;

/**
 * Módulo Cursos (RF01): Catálogo corporativo de cursos para formação de profissionais.
 */
@Entity
@Table(name = "curso")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    private String trilha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelCompetencia nivelRecomendado;

    @Column(nullable = false)
    private int cargaHorariaHoras;

    private String tags;

    @Column(nullable = false)
    private boolean ativo;

    public Curso() {
        this.nivelRecomendado = NivelCompetencia.INICIANTE;
        this.cargaHorariaHoras = 1;
        this.ativo = true;
    }

    public Curso(String titulo, String descricao, String trilha,
                 NivelCompetencia nivelRecomendado, int cargaHorariaHoras, String tags) {
        this();
        this.titulo = titulo;
        this.descricao = descricao;
        this.trilha = trilha;
        if (nivelRecomendado != null) {
            this.nivelRecomendado = nivelRecomendado;
        }
        this.cargaHorariaHoras = cargaHorariaHoras;
        this.tags = tags;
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
