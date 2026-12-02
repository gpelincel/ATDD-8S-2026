package com.gabrielpelincel.attd_project.modules.recomendacoes.dto;

import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.DocumentoInstitucional;

import java.time.LocalDateTime;

public class DocumentoInstitucionalResponseDTO {

    private Long id;
    private String titulo;
    private String categoria;
    private String conteudo;
    private String palavrasChave;
    private boolean ativo;
    private LocalDateTime atualizadoEm;

    public DocumentoInstitucionalResponseDTO() {
    }

    public DocumentoInstitucionalResponseDTO(DocumentoInstitucional doc) {
        this.id = doc.getId();
        this.titulo = doc.getTitulo();
        this.categoria = doc.getCategoria();
        this.conteudo = doc.getConteudo();
        this.palavrasChave = doc.getPalavrasChave();
        this.ativo = doc.isAtivo();
        this.atualizadoEm = doc.getAtualizadoEm();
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

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public String getPalavrasChave() {
        return palavrasChave;
    }

    public void setPalavrasChave(String palavrasChave) {
        this.palavrasChave = palavrasChave;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }
}
