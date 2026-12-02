package com.gabrielpelincel.attd_project.modules.recomendacoes.controller;

import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.RecomendacaoResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.SolicitarRecomendacaoRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.service.RecomendacaoRagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recomendacoes")
@CrossOrigin(origins = "*")
public class RecomendacaoController {

    private final RecomendacaoRagService recomendacaoService;

    public RecomendacaoController(RecomendacaoRagService recomendacaoService) {
        this.recomendacaoService = recomendacaoService;
    }

    @PostMapping("/documentos")
    public ResponseEntity<DocumentoInstitucionalResponseDTO> cadastrarDocumento(
            @RequestBody DocumentoInstitucionalRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recomendacaoService.cadastrarDocumento(request));
    }

    @GetMapping("/documentos")
    public ResponseEntity<List<DocumentoInstitucionalResponseDTO>> listarDocumentos() {
        return ResponseEntity.ok(recomendacaoService.listarDocumentosAtivos());
    }

    @PostMapping("/colaboradores/{colaboradorId}")
    public ResponseEntity<RecomendacaoResponseDTO> gerarRecomendacao(
            @PathVariable Long colaboradorId,
            @RequestBody(required = false) SolicitarRecomendacaoRequestDTO request) {
        return ResponseEntity.ok(recomendacaoService.gerarRecomendacaoParaColaborador(colaboradorId, request));
    }

    @GetMapping("/colaboradores/{colaboradorId}")
    public ResponseEntity<List<RecomendacaoResponseDTO>> listarHistoricoRecomendacoes(
            @PathVariable Long colaboradorId) {
        return ResponseEntity.ok(recomendacaoService.listarHistoricoRecomendacoes(colaboradorId));
    }
}
