package com.gabrielpelincel.attd_project.modules.competencias.controller;

import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificacaoCompetenciaResponseDTO;
import com.gabrielpelincel.attd_project.modules.competencias.dto.ClassificarCompetenciaRequestDTO;
import com.gabrielpelincel.attd_project.modules.competencias.service.CompetenciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competencias")
@CrossOrigin(origins = "*")
public class CompetenciaController {

    private final CompetenciaService competenciaService;

    public CompetenciaController(CompetenciaService competenciaService) {
        this.competenciaService = competenciaService;
    }

    @PostMapping("/classificar")
    public ResponseEntity<ClassificacaoCompetenciaResponseDTO> classificarCompetencia(
            @RequestBody ClassificarCompetenciaRequestDTO request) {
        return ResponseEntity.ok(competenciaService.classificarCompetencia(request));
    }

    @GetMapping("/colaboradores/{colaboradorId}")
    public ResponseEntity<ClassificacaoCompetenciaResponseDTO> consultarClassificacaoAtual(
            @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(competenciaService.consultarClassificacaoAtual(colaboradorId));
    }

    @GetMapping("/colaboradores/{colaboradorId}/historico")
    public ResponseEntity<List<ClassificacaoCompetenciaResponseDTO>> listarHistorico(
            @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(competenciaService.listarHistoricoColaborador(colaboradorId));
    }
}
