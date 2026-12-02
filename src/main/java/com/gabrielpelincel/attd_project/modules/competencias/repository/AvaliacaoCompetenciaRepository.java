package com.gabrielpelincel.attd_project.modules.competencias.repository;

import com.gabrielpelincel.attd_project.modules.competencias.domain.AvaliacaoCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvaliacaoCompetenciaRepository extends JpaRepository<AvaliacaoCompetencia, Long> {

    Optional<AvaliacaoCompetencia> findTopByColaboradorIdOrderByAvaliadoEmDescIdDesc(Long colaboradorId);

    List<AvaliacaoCompetencia> findByColaboradorIdOrderByAvaliadoEmDescIdDesc(Long colaboradorId);
}
