package com.gabrielpelincel.attd_project.modules.agentes.repository;

import com.gabrielpelincel.attd_project.modules.agentes.domain.SessaoOrientacaoAgente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessaoOrientacaoAgenteRepository extends JpaRepository<SessaoOrientacaoAgente, Long> {

    List<SessaoOrientacaoAgente> findByColaboradorIdOrderByCriadoEmDescIdDesc(Long colaboradorId);
}
