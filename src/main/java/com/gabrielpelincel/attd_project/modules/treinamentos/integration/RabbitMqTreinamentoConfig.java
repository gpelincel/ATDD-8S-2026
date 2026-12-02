package com.gabrielpelincel.attd_project.modules.treinamentos.integration;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Topologia RabbitMQ com filas duráveis e Dead-Letter Queue (DLQ) para treinamento resiliente de ML (RF05 / RNF02).
 */
@Configuration
@EnableScheduling
public class RabbitMqTreinamentoConfig {

    public static final String EXCHANGE_TREINAMENTO = "ml.treinamento.exchange";
    public static final String EXCHANGE_DLX = "ml.treinamento.dlx";

    public static final String FILA_SOLICITACOES = "ml.treinamento.solicitacoes";
    public static final String FILA_EVENTOS = "ml.treinamento.eventos";
    public static final String FILA_DLQ = "ml.treinamento.dlq";

    public static final String ROUTING_KEY_SOLICITAR = "ml.treinamento.solicitar";
    public static final String ROUTING_KEY_EVENTO = "ml.treinamento.evento";
    public static final String ROUTING_KEY_DLQ = "ml.treinamento.falha";

    @Bean
    public DirectExchange treinamentoExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_TREINAMENTO).durable(true).build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_DLX).durable(true).build();
    }

    @Bean
    public Queue filaSolicitacoesTreinamento() {
        return QueueBuilder.durable(FILA_SOLICITACOES)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_DLQ)
                .build();
    }

    @Bean
    public Queue filaEventosTreinamento() {
        return QueueBuilder.durable(FILA_EVENTOS).build();
    }

    @Bean
    public Queue filaDeadLetterTreinamento() {
        return QueueBuilder.durable(FILA_DLQ).build();
    }

    @Bean
    public Binding bindingSolicitacoes(Queue filaSolicitacoesTreinamento, DirectExchange treinamentoExchange) {
        return BindingBuilder.bind(filaSolicitacoesTreinamento)
                .to(treinamentoExchange)
                .with(ROUTING_KEY_SOLICITAR);
    }

    @Bean
    public Binding bindingEventos(Queue filaEventosTreinamento, DirectExchange treinamentoExchange) {
        return BindingBuilder.bind(filaEventosTreinamento)
                .to(treinamentoExchange)
                .with(ROUTING_KEY_EVENTO);
    }

    @Bean
    public Binding bindingDlq(Queue filaDeadLetterTreinamento, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(filaDeadLetterTreinamento)
                .to(deadLetterExchange)
                .with(ROUTING_KEY_DLQ);
    }
}
