package com.gabrielpelincel.attd_project.modules.colaboradores.dto;

public class ColaboradorRequestDTO {

    private String nome;
    private String email;
    private String cargo;
    private String departamento;
    private String competenciasDeclaradas;
    private Boolean autorizacaoAgenteIa;

    public ColaboradorRequestDTO() {
    }

    public ColaboradorRequestDTO(String nome, String email, String cargo, String departamento,
                                 String competenciasDeclaradas, Boolean autorizacaoAgenteIa) {
        this.nome = nome;
        this.email = email;
        this.cargo = cargo;
        this.departamento = departamento;
        this.competenciasDeclaradas = competenciasDeclaradas;
        this.autorizacaoAgenteIa = autorizacaoAgenteIa;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getCompetenciasDeclaradas() {
        return competenciasDeclaradas;
    }

    public void setCompetenciasDeclaradas(String competenciasDeclaradas) {
        this.competenciasDeclaradas = competenciasDeclaradas;
    }

    public Boolean getAutorizacaoAgenteIa() {
        return autorizacaoAgenteIa;
    }

    public void setAutorizacaoAgenteIa(Boolean autorizacaoAgenteIa) {
        this.autorizacaoAgenteIa = autorizacaoAgenteIa;
    }
}
