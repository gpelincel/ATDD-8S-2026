package com.gabrielpelincel.attd_project.modules.competencias.domain;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Competências (RF02 / RNF01): Registro auditável de avaliação e classificação de competência via ML.
 * Referencia o colaborador apenas por ID (colaboradorId) para manter baixo acoplamento entre módulos.
 */
@Entity
@Table(
        name = "avaliacao_competencia",
        indexes = {
                @Index(name = "idx_avaliacao_colaborador_data", columnList = "colaboradorId, avaliadoEm")
        }
)
public class AvaliacaoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long colaboradorId;

    @Column(nullable = false)
    private double notaTecnica;

    @Column(nullable = false)
    private int anosExperiencia;

    @Column(nullable = false)
    private int projetosEntregues;

    @Column(nullable = false)
    private int cursosConcluidos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelCompetencia nivelClassificado;

    @Column(nullable = false)
    private double confiancaModelo;

    @Column(nullable = false)
    private String versaoModelo;

    @Column(nullable = false)
    private String origemClassificacao;

    @Column(nullable = false)
    private long tempoProcessamentoMs;

    @Column(nullable = false)
    private LocalDateTime avaliadoEm;

    public AvaliacaoCompetencia() {
        this.avaliadoEm = LocalDateTime.now();
    }

    public AvaliacaoCompetencia(Long colaboradorId, double notaTecnica, int anosExperiencia,
                                int projetosEntregues, int cursosConcluidos,
                                NivelCompetencia nivelClassificado, double confiancaModelo,
                                String versaoModelo, String origemClassificacao, long tempoProcessamentoMs) {
        this();
        this.colaboradorId = colaboradorId;
        this.notaTecnica = notaTecnica;
        this.anosExperiencia = anosExperiencia;
        this.projetosEntregues = projetosEntregues;
        this.cursosConcluidos = cursosConcluidos;
        this.nivelClassificado = nivelClassificado;
        this.confiancaModelo = confiancaModelo;
        this.versaoModelo = versaoModelo;
        this.origemClassificacao = origemClassificacao;
        this.tempoProcessamentoMs = tempoProcessamentoMs;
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

    public double getNotaTecnica() {
        return notaTecnica;
    }

    public void setNotaTecnica(double notaTecnica) {
        this.notaTecnica = notaTecnica;
    }

    public int getAnosExperiencia() {
        return anosExperiencia;
    }

    public void setAnosExperiencia(int anosExperiencia) {
        this.anosExperiencia = anosExperiencia;
    }

    public int getProjetosEntregues() {
        return projetosEntregues;
    }

    public void setProjetosEntregues(int projetosEntregues) {
        this.projetosEntregues = projetosEntregues;
    }

    public int getCursosConcluidos() {
        return cursosConcluidos;
    }

    public void setCursosConcluidos(int cursosConcluidos) {
        this.cursosConcluidos = cursosConcluidos;
    }

    public NivelCompetencia getNivelClassificado() {
        return nivelClassificado;
    }

    public void setNivelClassificado(NivelCompetencia nivelClassificado) {
        this.nivelClassificado = nivelClassificado;
    }

    public double getConfiancaModelo() {
        return confiancaModelo;
    }

    public void setConfiancaModelo(double confiancaModelo) {
        this.confiancaModelo = confiancaModelo;
    }

    public String getVersaoModelo() {
        return versaoModelo;
    }

    public void setVersaoModelo(String versaoModelo) {
        this.versaoModelo = versaoModelo;
    }

    public String getOrigemClassificacao() {
        return origemClassificacao;
    }

    public void setOrigemClassificacao(String origemClassificacao) {
        this.origemClassificacao = origemClassificacao;
    }

    public long getTempoProcessamentoMs() {
        return tempoProcessamentoMs;
    }

    public void setTempoProcessamentoMs(long tempoProcessamentoMs) {
        this.tempoProcessamentoMs = tempoProcessamentoMs;
    }

    public LocalDateTime getAvaliadoEm() {
        return avaliadoEm;
    }

    public void setAvaliadoEm(LocalDateTime avaliadoEm) {
        this.avaliadoEm = avaliadoEm;
    }
}
