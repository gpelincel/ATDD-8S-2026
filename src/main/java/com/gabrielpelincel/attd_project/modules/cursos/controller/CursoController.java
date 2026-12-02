package com.gabrielpelincel.attd_project.modules.cursos.controller;

import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoRequestDTO;
import com.gabrielpelincel.attd_project.modules.cursos.dto.CursoResponseDTO;
import com.gabrielpelincel.attd_project.modules.cursos.service.CursoService;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@CrossOrigin(origins = "*")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @PostMapping
    public ResponseEntity<CursoResponseDTO> cadastrarCurso(@RequestBody CursoRequestDTO request) {
        CursoResponseDTO response = cursoService.cadastrarCurso(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CursoResponseDTO>> listarCursos(
            @RequestParam(required = false) String trilha,
            @RequestParam(required = false) NivelCompetencia nivel) {
        return ResponseEntity.ok(cursoService.listarCursos(trilha, nivel));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CursoResponseDTO> buscarCurso(@PathVariable Long id) {
        return ResponseEntity.ok(cursoService.buscarPorId(id));
    }
}
