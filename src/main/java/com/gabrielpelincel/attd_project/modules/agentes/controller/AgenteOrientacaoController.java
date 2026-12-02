package com.gabrielpelincel.attd_project.modules.agentes.controller;

import com.gabrielpelincel.attd_project.modules.agentes.dto.SessaoOrientacaoAgenteResponseDTO;
import com.gabrielpelincel.attd_project.modules.agentes.dto.SolicitarOrientacaoAgenteRequestDTO;
import com.gabrielpelincel.attd_project.modules.agentes.service.AgenteOrientacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agentes")
@CrossOrigin(origins = "*")
public class AgenteOrientacaoController {

    private final AgenteOrientacaoService agenteOrientacaoService;

    public AgenteOrientacaoController(AgenteOrientacaoService agenteOrientacaoService) {
        this.agenteOrientacaoService = agenteOrientacaoService;
    }

    @PostMapping("/orientacoes")
    public ResponseEntity<SessaoOrientacaoAgenteResponseDTO> solicitarOrientacao(
            @RequestBody SolicitarOrientacaoAgenteRequestDTO request) {
        return ResponseEntity.ok(agenteOrientacaoService.solicitarOrientacao(request));
    }

    @GetMapping("/colaboradores/{colaboradorId}/orientacoes")
    public ResponseEntity<List<SessaoOrientacaoAgenteResponseDTO>> listarOrientacoes(
            @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(agenteOrientacaoService.listarOrientacoesPorColaborador(colaboradorId));
    }
}
