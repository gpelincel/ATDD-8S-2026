package com.gabrielpelincel.attd_project.modules.recomendacoes.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Recomendações (RF03): Registro persistido das recomendações geradas via RAG para o colaborador.
 */
@Entity
@Table(name = "recomendacao_gerada")
public class RecomendacaoGerada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long colaboradorId;

    private String objetivoAprendizagem;

    @Column(nullable = false, length = 2000)
    private String cursosRecomendadosResumo;

    @Column(nullable = false, length = 1500)
    private String fontesInstitucionaisCitadas;

    @Column(nullable = false, length = 2000)
    private String sinteseOrientadora;

    @Column(nullable = false)
    private String origemMotor;

    @Column(nullable = false)
    private LocalDateTime geradoEm;

    public RecomendacaoGerada() {
        this.geradoEm = LocalDateTime.now();
    }

    public RecomendacaoGerada(Long colaboradorId, String objetivoAprendizagem,
                              String cursosRecomendadosResumo, String fontesInstitucionaisCitadas,
                              String sinteseOrientadora, String origemMotor) {
        this();
        this.colaboradorId = colaboradorId;
        this.objetivoAprendizagem = objetivoAprendizagem;
        this.cursosRecomendadosResumo = cursosRecomendadosResumo;
        this.fontesInstitucionaisCitadas = fontesInstitucionaisCitadas;
        this.sinteseOrientadora = sinteseOrientadora;
        this.origemMotor = origemMotor;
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

    public String getObjetivoAprendizagem() {
        return objetivoAprendizagem;
    }

    public void setObjetivoAprendizagem(String objetivoAprendizagem) {
        this.objetivoAprendizagem = objetivoAprendizagem;
    }

    public String getCursosRecomendadosResumo() {
        return cursosRecomendadosResumo;
    }

    public void setCursosRecomendadosResumo(String cursosRecomendadosResumo) {
        this.cursosRecomendadosResumo = cursosRecomendadosResumo;
    }

    public String getFontesInstitucionaisCitadas() {
        return fontesInstitucionaisCitadas;
    }

    public void setFontesInstitucionaisCitadas(String fontesInstitucionaisCitadas) {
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
