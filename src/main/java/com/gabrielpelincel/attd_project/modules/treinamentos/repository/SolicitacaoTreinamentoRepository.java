package com.gabrielpelincel.attd_project.modules.treinamentos.repository;

import com.gabrielpelincel.attd_project.modules.treinamentos.domain.SolicitacaoTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.domain.StatusTreinamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SolicitacaoTreinamentoRepository extends JpaRepository<SolicitacaoTreinamento, Long> {

    Optional<SolicitacaoTreinamento> findByProtocolo(String protocolo);

    List<SolicitacaoTreinamento> findAllByOrderBySolicitadoEmDescIdDesc();

    List<SolicitacaoTreinamento> findByStatusOrderBySolicitadoEmAsc(StatusTreinamento status);
}
