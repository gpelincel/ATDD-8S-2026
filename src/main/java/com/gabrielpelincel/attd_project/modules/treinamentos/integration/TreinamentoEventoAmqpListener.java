package com.gabrielpelincel.attd_project.modules.treinamentos.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.EventoTreinamentoDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.service.TreinamentoModeloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor AMQP que recebe atualizações assíncronas de progresso e conclusão
 * do Worker Python de treinamento via RabbitMQ (RF05).
 */
@Component
public class TreinamentoEventoAmqpListener {

    private static final Logger log = LoggerFactory.getLogger(TreinamentoEventoAmqpListener.class);

    private final TreinamentoModeloService treinamentoService;
    private final ObjectMapper objectMapper;

    public TreinamentoEventoAmqpListener(TreinamentoModeloService treinamentoService) {
        this.treinamentoService = treinamentoService;
        this.objectMapper = new ObjectMapper();
    }

    @RabbitListener(queues = RabbitMqTreinamentoConfig.FILA_EVENTOS)
    public void receberEventoAndamento(String payloadJson) {
        try {
            EventoTreinamentoDTO evento = objectMapper.readValue(payloadJson, EventoTreinamentoDTO.class);
            treinamentoService.processarEventoAndamento(evento);
        } catch (Exception ex) {
            log.error("Erro ao processar evento AMQP de treinamento: {}", ex.getMessage());
            throw new IllegalArgumentException("Payload de evento de treinamento inválido", ex);
        }
    }
}
