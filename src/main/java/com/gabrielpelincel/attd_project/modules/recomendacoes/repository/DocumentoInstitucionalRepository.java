package com.gabrielpelincel.attd_project.modules.recomendacoes.repository;

import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.DocumentoInstitucional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoInstitucionalRepository extends JpaRepository<DocumentoInstitucional, Long> {

    List<DocumentoInstitucional> findByAtivoTrue();
}
