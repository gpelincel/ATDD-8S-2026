package com.gabrielpelincel.attd_project.modules.cursos.repository;

import com.gabrielpelincel.attd_project.modules.cursos.domain.Curso;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findByAtivoTrue();

    List<Curso> findByTrilhaIgnoreCaseAndAtivoTrue(String trilha);

    List<Curso> findByNivelRecomendadoAndAtivoTrue(NivelCompetencia nivelRecomendado);

    List<Curso> findByTrilhaIgnoreCaseAndNivelRecomendadoAndAtivoTrue(String trilha, NivelCompetencia nivelRecomendado);
}
