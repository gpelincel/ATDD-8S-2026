package com.gabrielpelincel.attd_project.modules.recomendacoes.repository;

import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.RecomendacaoGerada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecomendacaoGeradaRepository extends JpaRepository<RecomendacaoGerada, Long> {

    List<RecomendacaoGerada> findByColaboradorIdOrderByGeradoEmDescIdDesc(Long colaboradorId);
}
