package com.gabrielpelincel.attd_project.modules.cursos.service;

import com.gabrielpelincel.attd_project.modules.cursos.domain.Curso;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoResponseDTO;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.cursos.repository.CursoRepository;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoService implements CursoCatalogoPort {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Transactional
    public CursoResponseDTO cadastrarCurso(CursoRequestDTO request) {
        validarRequest(request);

        NivelCompetencia nivel = request.getNivelRecomendado() != null
                ? request.getNivelRecomendado()
                : NivelCompetencia.INICIANTE;

        Curso curso = new Curso(
                request.getTitulo().trim(),
                request.getDescricao(),
                request.getTrilha() != null ? request.getTrilha().trim() : null,
                nivel,
                request.getCargaHorariaHoras(),
                request.getTags()
        );

        Curso salvo = cursoRepository.save(curso);
        return new CursoResponseDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarCursos(String trilha, NivelCompetencia nivel) {
        boolean temTrilha = trilha != null && !trilha.isBlank();
        boolean temNivel = nivel != null;

        List<Curso> cursos;
        if (temTrilha && temNivel) {
            cursos = cursoRepository.findByTrilhaIgnoreCaseAndNivelRecomendadoAndAtivoTrue(trilha.trim(), nivel);
        } else if (temTrilha) {
            cursos = cursoRepository.findByTrilhaIgnoreCaseAndAtivoTrue(trilha.trim());
        } else if (temNivel) {
            cursos = cursoRepository.findByNivelRecomendadoAndAtivoTrue(nivel);
        } else {
            cursos = cursoRepository.findByAtivoTrue();
        }

        return cursos.stream()
                .map(CursoResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public CursoResponseDTO buscarPorId(Long id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado com o ID: " + id));
        return new CursoResponseDTO(curso);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CursoCatalogoItem> listarCursosAtivos() {
        return cursoRepository.findByAtivoTrue().stream()
                .map(this::paraCatalogoItem)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CursoCatalogoItem> buscarCursosPorNivel(NivelCompetencia nivel) {
        return cursoRepository.findByNivelRecomendadoAndAtivoTrue(nivel).stream()
                .map(this::paraCatalogoItem)
                .toList();
    }

    private CursoCatalogoItem paraCatalogoItem(Curso curso) {
        return new CursoCatalogoItem(
                curso.getId(),
                curso.getTitulo(),
                curso.getDescricao(),
                curso.getTrilha(),
                curso.getNivelRecomendado(),
                curso.getCargaHorariaHoras(),
                curso.getTags()
        );
    }

    private void validarRequest(CursoRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Os dados do curso são obrigatórios.");
        }
        if (request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new IllegalArgumentException("O título do curso é obrigatório.");
        }
        if (request.getCargaHorariaHoras() == null || request.getCargaHorariaHoras() <= 0) {
            throw new IllegalArgumentException("A carga horária do curso deve ser maior que zero.");
        }
    }
}
