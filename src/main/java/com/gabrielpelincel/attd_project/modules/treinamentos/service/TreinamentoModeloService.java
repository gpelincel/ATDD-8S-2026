package com.gabrielpelincel.attd_project.modules.treinamentos.service;

import com.gabrielpelincel.attd_project.modules.treinamentos.domain.SolicitacaoTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.domain.StatusTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.EventoTreinamentoDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitacaoTreinamentoResponseDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitarTreinamentoRequestDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.port.PublicadorTreinamentoAmqpPort;
import com.gabrielpelincel.attd_project.modules.treinamentos.repository.SolicitacaoTreinamentoRepository;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class TreinamentoModeloService {

    private static final Logger log = LoggerFactory.getLogger(TreinamentoModeloService.class);

    private final SolicitacaoTreinamentoRepository treinamentoRepository;
    private final PublicadorTreinamentoAmqpPort publicadorAmqpPort;
    private final MeterRegistry meterRegistry;

    public TreinamentoModeloService(SolicitacaoTreinamentoRepository treinamentoRepository,
                                    PublicadorTreinamentoAmqpPort publicadorAmqpPort,
                                    MeterRegistry meterRegistry) {
        this.treinamentoRepository = treinamentoRepository;
        this.publicadorAmqpPort = publicadorAmqpPort;
        this.meterRegistry = meterRegistry;
    }

    /**
     * RF05 + RNF02: Aceita a solicitação de treinamento imediatamente e garante retenção resiliente
     * tanto via fila durável RabbitMQ (quando o serviço Python ML está offline) quanto via contingência
     * local Outbox (caso o próprio broker esteja temporariamente indisponível).
     */
    @Transactional
    public SolicitacaoTreinamentoResponseDTO solicitarTreinamento(SolicitarTreinamentoRequestDTO request) {
        if (request == null || request.getTipoModelo() == null || request.getTipoModelo().isBlank()) {
            throw new IllegalArgumentException("O tipo de modelo a ser treinado é obrigatório.");
        }

        String protocolo = "TRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String dataset = (request.getDatasetReferencia() != null && !request.getDatasetReferencia().isBlank())
                ? request.getDatasetReferencia().trim()
                : "avaliacoes-corporativas-2026";

        SolicitacaoTreinamento solicitacao = new SolicitacaoTreinamento(
                protocolo,
                request.getSolicitanteId(),
                request.getTipoModelo().trim().toUpperCase(Locale.ROOT),
                dataset
        );

        tentarPublicarNaFila(solicitacao);
        SolicitacaoTreinamento salva = treinamentoRepository.save(solicitacao);
        return new SolicitacaoTreinamentoResponseDTO(salva);
    }

    @Scheduled(fixedDelayString = "${treinamento.contingencia.intervalo-ms:30000}",
               initialDelayString = "${treinamento.contingencia.delay-inicial-ms:30000}")
    @Transactional
    public int reprocessarSolicitacoesEmContingencia() {
        List<SolicitacaoTreinamento> pendentes =
                treinamentoRepository.findByStatusOrderBySolicitadoEmAsc(StatusTreinamento.ACEITO_CONTINGENCIA);

        int despachadas = 0;
        for (SolicitacaoTreinamento item : pendentes) {
            tentarPublicarNaFila(item);
            treinamentoRepository.save(item);
            if (item.getStatus() == StatusTreinamento.ENFILEIRADO) {
                despachadas++;
            }
        }
        return despachadas;
    }

    @Transactional
    public SolicitacaoTreinamentoResponseDTO processarEventoAndamento(EventoTreinamentoDTO evento) {
        if (evento == null || evento.getProtocolo() == null || evento.getProtocolo().isBlank()) {
            throw new IllegalArgumentException("O protocolo do evento de treinamento é obrigatório.");
        }

        SolicitacaoTreinamento solicitacao = treinamentoRepository.findByProtocolo(evento.getProtocolo().trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Solicitação de treinamento não encontrada para o protocolo: " + evento.getProtocolo()));

        StatusTreinamento novoStatus = converterStatus(evento.getStatus());
        int progresso = evento.getPercentualProgresso() != null
                ? evento.getPercentualProgresso()
                : (novoStatus == StatusTreinamento.CONCLUIDO ? 100 : solicitacao.getPercentualProgresso());

        solicitacao.atualizarAndamento(
                novoStatus,
                progresso,
                evento.getMensagem(),
                evento.getVersaoModelo(),
                evento.getAcuracia()
        );

        return new SolicitacaoTreinamentoResponseDTO(treinamentoRepository.save(solicitacao));
    }

    @Transactional(readOnly = true)
    public SolicitacaoTreinamentoResponseDTO consultarPorId(Long id) {
        SolicitacaoTreinamento solicitacao = treinamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Solicitação de treinamento não encontrada com o ID: " + id));
        return new SolicitacaoTreinamentoResponseDTO(solicitacao);
    }

    @Transactional(readOnly = true)
    public SolicitacaoTreinamentoResponseDTO consultarPorProtocolo(String protocolo) {
        SolicitacaoTreinamento solicitacao = treinamentoRepository.findByProtocolo(protocolo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Solicitação de treinamento não encontrada com o protocolo: " + protocolo));
        return new SolicitacaoTreinamentoResponseDTO(solicitacao);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoTreinamentoResponseDTO> listarSolicitacoes() {
        return treinamentoRepository.findAllByOrderBySolicitadoEmDescIdDesc()
                .stream()
                .map(SolicitacaoTreinamentoResponseDTO::new)
                .toList();
    }

    private void tentarPublicarNaFila(SolicitacaoTreinamento solicitacao) {
        try {
            publicadorAmqpPort.publicarSolicitacaoTreinamento(
                    new PublicadorTreinamentoAmqpPort.ComandoTreinamentoMl(
                            solicitacao.getProtocolo(),
                            solicitacao.getTipoModelo(),
                            solicitacao.getDatasetReferencia()
                    )
            );
            solicitacao.marcarComoEnfileirado();
            meterRegistry.counter("treinamentos.enfileirados.total").increment();
        } catch (Exception ex) {
            log.warn("Falha ao despachar treinamento {} para fila AMQP ({}). Retendo em contingência (RNF02).",
                    solicitacao.getProtocolo(), ex.getMessage());
            solicitacao.registrarContingenciaIndisponibilidade();
            meterRegistry.counter("treinamentos.contingencia.total").increment();
        }
    }

    private StatusTreinamento converterStatus(String statusTexto) {
        if (statusTexto == null || statusTexto.isBlank()) {
            return StatusTreinamento.EM_PROCESSAMENTO;
        }
        try {
            return StatusTreinamento.valueOf(statusTexto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return StatusTreinamento.EM_PROCESSAMENTO;
        }
    }
}
