package com.gabrielpelincel.attd_project.modules.recomendacoes.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Recomendações (RF03): Documento institucional utilizado como base de conhecimento
 * para recuperação de contexto semântico/lexical pelo mecanismo RAG.
 */
@Entity
@Table(name = "documento_institucional")
public class DocumentoInstitucional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false, length = 3000)
    private String conteudo;

    private String palavrasChave;

    @Column(nullable = false)
    private boolean ativo;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    public DocumentoInstitucional() {
        this.ativo = true;
        this.atualizadoEm = LocalDateTime.now();
    }

    public DocumentoInstitucional(String titulo, String categoria, String conteudo, String palavrasChave) {
        this();
        this.titulo = titulo;
        this.categoria = categoria;
        this.conteudo = conteudo;
        this.palavrasChave = palavrasChave;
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
