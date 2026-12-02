package com.gabrielpelincel.attd_project.modules.competencias.dto;

import com.gabrielpelincel.attd_project.modules.competencias.domain.AvaliacaoCompetencia;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

import java.time.LocalDateTime;

public class ClassificacaoCompetenciaResponseDTO {

    private Long avaliacaoId;
    private Long colaboradorId;
    private NivelCompetencia nivelCompetencia;
    private double confiancaModelo;
    private String versaoModelo;
    private String origemClassificacao;
    private long tempoProcessamentoMs;
    private LocalDateTime avaliadoEm;

    public ClassificacaoCompetenciaResponseDTO() {
    }

    public ClassificacaoCompetenciaResponseDTO(AvaliacaoCompetencia avaliacao) {
        this.avaliacaoId = avaliacao.getId();
        this.colaboradorId = avaliacao.getColaboradorId();
        this.nivelCompetencia = avaliacao.getNivelClassificado();
        this.confiancaModelo = avaliacao.getConfiancaModelo();
        this.versaoModelo = avaliacao.getVersaoModelo();
        this.origemClassificacao = avaliacao.getOrigemClassificacao();
        this.tempoProcessamentoMs = avaliacao.getTempoProcessamentoMs();
        this.avaliadoEm = avaliacao.getAvaliadoEm();
    }

    public Long getAvaliacaoId() {
        return avaliacaoId;
    }

    public void setAvaliacaoId(Long avaliacaoId) {
        this.avaliacaoId = avaliacaoId;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public NivelCompetencia getNivelCompetencia() {
        return nivelCompetencia;
    }

    public void setNivelCompetencia(NivelCompetencia nivelCompetencia) {
        this.nivelCompetencia = nivelCompetencia;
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
