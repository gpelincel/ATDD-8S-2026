package com.gabrielpelincel.attd_project.modules.colaboradores.dto;

import com.gabrielpelincel.attd_project.modules.colaboradores.domain.Colaborador;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

import java.time.LocalDateTime;

public class ColaboradorResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String cargo;
    private String departamento;
    private String competenciasDeclaradas;
    private NivelCompetencia nivelCompetencia;
    private boolean autorizacaoAgenteIa;
    private LocalDateTime criadoEm;

    public ColaboradorResponseDTO() {
    }

    public ColaboradorResponseDTO(Colaborador colaborador) {
        this.id = colaborador.getId();
        this.nome = colaborador.getNome();
        this.email = colaborador.getEmail();
        this.cargo = colaborador.getCargo();
        this.departamento = colaborador.getDepartamento();
        this.competenciasDeclaradas = colaborador.getCompetenciasDeclaradas();
        this.nivelCompetencia = colaborador.getNivelCompetencia();
        this.autorizacaoAgenteIa = colaborador.isAutorizacaoAgenteIa();
        this.criadoEm = colaborador.getCriadoEm();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public NivelCompetencia getNivelCompetencia() {
        return nivelCompetencia;
    }

    public void setNivelCompetencia(NivelCompetencia nivelCompetencia) {
        this.nivelCompetencia = nivelCompetencia;
    }

    public boolean isAutorizacaoAgenteIa() {
        return autorizacaoAgenteIa;
    }

    public void setAutorizacaoAgenteIa(boolean autorizacaoAgenteIa) {
        this.autorizacaoAgenteIa = autorizacaoAgenteIa;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }
}
