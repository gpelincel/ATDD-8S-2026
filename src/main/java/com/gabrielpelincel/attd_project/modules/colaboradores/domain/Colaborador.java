package com.gabrielpelincel.attd_project.modules.colaboradores.domain;

import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Módulo Colaboradores (RF01): Entidade raiz do agregado de Colaborador corporativo.
 */
@Entity
@Table(name = "colaborador")
public class Colaborador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String cargo;

    private String departamento;

    private String competenciasDeclaradas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelCompetencia nivelCompetencia;

    @Column(nullable = false)
    private boolean autorizacaoAgenteIa;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public Colaborador() {
        this.nivelCompetencia = NivelCompetencia.NAO_AVALIADO;
        this.autorizacaoAgenteIa = false;
        this.criadoEm = LocalDateTime.now();
    }

    public Colaborador(String nome, String email, String cargo, String departamento, String competenciasDeclaradas) {
        this();
        this.nome = nome;
        this.email = email;
        this.cargo = cargo;
        this.departamento = departamento;
        this.competenciasDeclaradas = competenciasDeclaradas;
    }

    public void atualizarNivelCompetencia(NivelCompetencia novoNivel) {
        if (novoNivel == null) {
            throw new IllegalArgumentException("O nível de competência não pode ser nulo.");
        }
        this.nivelCompetencia = novoNivel;
    }

    public void definirAutorizacaoAgenteIa(boolean autorizado) {
        this.autorizacaoAgenteIa = autorizado;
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
