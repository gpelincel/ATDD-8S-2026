package com.gabrielpelincel.attd_project.modules.recomendacoes.dto;

public class DocumentoInstitucionalRequestDTO {

    private String titulo;
    private String categoria;
    private String conteudo;
    private String palavrasChave;

    public DocumentoInstitucionalRequestDTO() {
    }

    public DocumentoInstitucionalRequestDTO(String titulo, String categoria, String conteudo, String palavrasChave) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.conteudo = conteudo;
        this.palavrasChave = palavrasChave;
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
}
