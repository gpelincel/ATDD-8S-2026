package com.gabrielpelincel.attd_project.modules.treinamentos.integration;

import com.gabrielpelincel.attd_project.modules.treinamentos.port.PublicadorTreinamentoAmqpPort;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Adaptador AMQP para envio de solicitações persistentes de treinamento ao RabbitMQ (RNF02).
 */
@Component
public class RabbitMqTreinamentoPublisherAdapter implements PublicadorTreinamentoAmqpPort {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqTreinamentoPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publicarSolicitacaoTreinamento(ComandoTreinamentoMl comando) {
        String json = String.format(
                "{\"protocolo\":\"%s\",\"tipoModelo\":\"%s\",\"datasetReferencia\":\"%s\"}",
                escaparJson(comando.protocolo()),
                escaparJson(comando.tipoModelo()),
                escaparJson(comando.datasetReferencia() != null ? comando.datasetReferencia() : "dataset-corporativo-padrao")
        );

        Message mensagemPersistente = MessageBuilder
                .withBody(json.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();

        rabbitTemplate.send(
                RabbitMqTreinamentoConfig.EXCHANGE_TREINAMENTO,
                RabbitMqTreinamentoConfig.ROUTING_KEY_SOLICITAR,
                mensagemPersistente
        );
    }

    private String escaparJson(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
