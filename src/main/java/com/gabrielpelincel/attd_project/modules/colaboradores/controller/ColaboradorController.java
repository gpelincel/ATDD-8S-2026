package com.gabrielpelincel.attd_project.modules.colaboradores.controller;

import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.service.ColaboradorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/colaboradores")
@CrossOrigin(origins = "*")
public class ColaboradorController {

    private final ColaboradorService colaboradorService;

    public ColaboradorController(ColaboradorService colaboradorService) {
        this.colaboradorService = colaboradorService;
    }

    @PostMapping
    public ResponseEntity<ColaboradorResponseDTO> cadastrarColaborador(@RequestBody ColaboradorRequestDTO request) {
        ColaboradorResponseDTO response = colaboradorService.cadastrarColaborador(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ColaboradorResponseDTO>> listarColaboradores(
            @RequestParam(required = false) String departamento) {
        return ResponseEntity.ok(colaboradorService.listarColaboradores(departamento));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ColaboradorResponseDTO> buscarColaborador(@PathVariable Long id) {
        return ResponseEntity.ok(colaboradorService.buscarPorId(id));
    }

    @PatchMapping("/{id}/autorizacao-agente-ia")
    public ResponseEntity<ColaboradorResponseDTO> alterarAutorizacaoAgenteIa(
            @PathVariable Long id,
            @RequestParam boolean autorizado) {
        return ResponseEntity.ok(colaboradorService.alterarConsentimentoAgenteIa(id, autorizado));
    }
}
