package com.gabrielpelincel.attd_project.modules.colaboradores.service;

import com.gabrielpelincel.attd_project.modules.colaboradores.domain.Colaborador;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorRequestDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.dto.ColaboradorResponseDTO;
import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.colaboradores.repository.ColaboradorRepository;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColaboradorService implements ColaboradorPort {

    private final ColaboradorRepository colaboradorRepository;

    public ColaboradorService(ColaboradorRepository colaboradorRepository) {
        this.colaboradorRepository = colaboradorRepository;
    }

    @Transactional
    public ColaboradorResponseDTO cadastrarColaborador(ColaboradorRequestDTO request) {
        validarCadastro(request);

        String emailNormalizado = request.getEmail().trim().toLowerCase();
        if (colaboradorRepository.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new IllegalArgumentException("Já existe um colaborador cadastrado com o e-mail: " + emailNormalizado);
        }

        Colaborador colaborador = new Colaborador(
                request.getNome().trim(),
                emailNormalizado,
                request.getCargo().trim(),
                request.getDepartamento() != null ? request.getDepartamento().trim() : null,
                request.getCompetenciasDeclaradas()
        );

        if (Boolean.TRUE.equals(request.getAutorizacaoAgenteIa())) {
            colaborador.definirAutorizacaoAgenteIa(true);
        }

        Colaborador salvo = colaboradorRepository.save(colaborador);
        return new ColaboradorResponseDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<ColaboradorResponseDTO> listarColaboradores(String departamento) {
        List<Colaborador> lista = (departamento != null && !departamento.isBlank())
                ? colaboradorRepository.findByDepartamentoIgnoreCase(departamento.trim())
                : colaboradorRepository.findAll();

        return lista.stream()
                .map(ColaboradorResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ColaboradorResponseDTO buscarPorId(Long id) {
        Colaborador colaborador = obterEntidadePorId(id);
        return new ColaboradorResponseDTO(colaborador);
    }

    @Override
    @Transactional(readOnly = true)
    public ColaboradorResumo buscarResumoPorId(Long colaboradorId) {
        Colaborador colaborador = obterEntidadePorId(colaboradorId);
        return new ColaboradorResumo(
                colaborador.getId(),
                colaborador.getNome(),
                colaborador.getCargo(),
                colaborador.getDepartamento(),
                colaborador.getCompetenciasDeclaradas(),
                colaborador.getNivelCompetencia(),
                colaborador.isAutorizacaoAgenteIa()
        );
    }

    @Override
    @Transactional
    public void atualizarNivelCompetencia(Long colaboradorId, NivelCompetencia novoNivel) {
        Colaborador colaborador = obterEntidadePorId(colaboradorId);
        colaborador.atualizarNivelCompetencia(novoNivel);
        colaboradorRepository.save(colaborador);
    }

    @Override
    @Transactional
    public void atualizarAutorizacaoAgenteIa(Long colaboradorId, boolean autorizado) {
        Colaborador colaborador = obterEntidadePorId(colaboradorId);
        colaborador.definirAutorizacaoAgenteIa(autorizado);
        colaboradorRepository.save(colaborador);
    }

    @Transactional
    public ColaboradorResponseDTO alterarConsentimentoAgenteIa(Long colaboradorId, boolean autorizado) {
        Colaborador colaborador = obterEntidadePorId(colaboradorId);
        colaborador.definirAutorizacaoAgenteIa(autorizado);
        return new ColaboradorResponseDTO(colaboradorRepository.save(colaborador));
    }

    private Colaborador obterEntidadePorId(Long id) {
        return colaboradorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado com o ID: " + id));
    }

    private void validarCadastro(ColaboradorRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Os dados do colaborador são obrigatórios.");
        }
        if (request.getNome() == null || request.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do colaborador é obrigatório.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank() || !request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Um e-mail válido é obrigatório.");
        }
        if (request.getCargo() == null || request.getCargo().isBlank()) {
            throw new IllegalArgumentException("O cargo do colaborador é obrigatório.");
        }
    }
}
