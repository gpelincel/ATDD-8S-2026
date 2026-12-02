package com.gabrielpelincel.attd_project.modules.treinamentos.controller;

import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitacaoTreinamentoResponseDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitarTreinamentoRequestDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.service.TreinamentoModeloService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/treinamentos")
@CrossOrigin(origins = "*")
public class TreinamentoController {

    private final TreinamentoModeloService treinamentoService;

    public TreinamentoController(TreinamentoModeloService treinamentoService) {
        this.treinamentoService = treinamentoService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoTreinamentoResponseDTO> solicitarTreinamento(
            @RequestBody SolicitarTreinamentoRequestDTO request) {
        SolicitacaoTreinamentoResponseDTO response = treinamentoService.solicitarTreinamento(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SolicitacaoTreinamentoResponseDTO>> listarSolicitacoes() {
        return ResponseEntity.ok(treinamentoService.listarSolicitacoes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoTreinamentoResponseDTO> consultarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(treinamentoService.consultarPorId(id));
    }

    @GetMapping("/protocolos/{protocolo}")
    public ResponseEntity<SolicitacaoTreinamentoResponseDTO> consultarPorProtocolo(@PathVariable String protocolo) {
        return ResponseEntity.ok(treinamentoService.consultarPorProtocolo(protocolo));
    }

    @PostMapping("/contingencia/reprocessar")
    public ResponseEntity<Map<String, Integer>> reprocessarContingencia() {
        int despachadas = treinamentoService.reprocessarSolicitacoesEmContingencia();
        return ResponseEntity.ok(Map.of("solicitacoesDespachadas", despachadas));
    }
}
