package com.gabrielpelincel.attd_project.modules.colaboradores.repository;

import com.gabrielpelincel.attd_project.modules.colaboradores.domain.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {

    Optional<Colaborador> findByEmailIgnoreCase(String email);

    List<Colaborador> findByDepartamentoIgnoreCase(String departamento);
}
