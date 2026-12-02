package com.gabrielpelincel.attd_project.modules.treinamentos;

import com.gabrielpelincel.attd_project.modules.treinamentos.controller.TreinamentoController;
import com.gabrielpelincel.attd_project.modules.treinamentos.domain.SolicitacaoTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.domain.StatusTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.EventoTreinamentoDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitacaoTreinamentoResponseDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitarTreinamentoRequestDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.integration.RabbitMqTreinamentoConfig;
import com.gabrielpelincel.attd_project.modules.treinamentos.integration.RabbitMqTreinamentoPublisherAdapter;
import com.gabrielpelincel.attd_project.modules.treinamentos.integration.TreinamentoEventoAmqpListener;
import com.gabrielpelincel.attd_project.modules.treinamentos.port.PublicadorTreinamentoAmqpPort;
import com.gabrielpelincel.attd_project.modules.treinamentos.repository.SolicitacaoTreinamentoRepository;
import com.gabrielpelincel.attd_project.modules.treinamentos.service.TreinamentoModeloService;
import com.gabrielpelincel.attd_project.shared.exception.RecursoNaoEncontradoException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RF05 / RNF02 - Testes de Serviço, Mensageria RabbitMQ e Controller de Treinamentos")
class TreinamentoModuleTest {

    @Mock
    private SolicitacaoTreinamentoRepository treinamentoRepository;

    @Mock
    private PublicadorTreinamentoAmqpPort publicadorAmqpPort;

    private SimpleMeterRegistry meterRegistry;
    private TreinamentoModeloService treinamentoService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        treinamentoService = new TreinamentoModeloService(
                treinamentoRepository, publicadorAmqpPort, meterRegistry
        );
    }

    @Test
    @DisplayName("RF05 - Deve enfileirar solicitação de treinamento quando mensageria está ativa")
    void deveEnfileirarSolicitacaoComSucesso() {
        when(treinamentoRepository.save(any(SolicitacaoTreinamento.class))).thenAnswer(inv -> {
            SolicitacaoTreinamento s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        SolicitacaoTreinamentoResponseDTO resp = treinamentoService.solicitarTreinamento(
                new SolicitarTreinamentoRequestDTO(10L, "classificador_competencia", "dataset-q4")
        );

        assertEquals(1L, resp.getId());
        assertTrue(resp.getProtocolo().startsWith("TRN-"));
        assertEquals(StatusTreinamento.ENFILEIRADO, resp.getStatus());
        assertEquals(10, resp.getPercentualProgresso());
        assertEquals(1.0, meterRegistry.counter("treinamentos.enfileirados.total").count());
    }

    @Test
    @DisplayName("RNF02 - Deve continuar aceitando solicitações em contingência quando serviço/broker ML estiver indisponível e reprocessar depois")
    void deveAceitarEmContingenciaQuandoIndisponivelEReprocessarDepois() {
        doThrow(new AmqpConnectException(new RuntimeException("Broker offline")))
                .when(publicadorAmqpPort).publicarSolicitacaoTreinamento(any());
        when(treinamentoRepository.save(any(SolicitacaoTreinamento.class))).thenAnswer(inv -> inv.getArgument(0));

        SolicitacaoTreinamentoResponseDTO aceita = treinamentoService.solicitarTreinamento(
                new SolicitarTreinamentoRequestDTO(5L, "CLASSIFICADOR_COMPETENCIA", null)
        );

        assertEquals(StatusTreinamento.ACEITO_CONTINGENCIA, aceita.getStatus());
        assertEquals(5, aceita.getPercentualProgresso());
        assertEquals(1.0, meterRegistry.counter("treinamentos.contingencia.total").count());

        // Simula recuperação da infraestrutura e reprocessamento automático (Outbox)
        reset(publicadorAmqpPort);
        SolicitacaoTreinamento pendente = new SolicitacaoTreinamento(
                aceita.getProtocolo(), 5L, "CLASSIFICADOR_COMPETENCIA", "dataset-2026"
        );
        pendente.registrarContingenciaIndisponibilidade();
        when(treinamentoRepository.findByStatusOrderBySolicitadoEmAsc(StatusTreinamento.ACEITO_CONTINGENCIA))
                .thenReturn(List.of(pendente));
        when(treinamentoRepository.save(any(SolicitacaoTreinamento.class))).thenAnswer(inv -> inv.getArgument(0));

        int despachadas = treinamentoService.reprocessarSolicitacoesEmContingencia();
        assertEquals(1, despachadas);
        assertEquals(StatusTreinamento.ENFILEIRADO, pendente.getStatus());
    }

    @Test
    @DisplayName("RF05 - Deve atualizar andamento de treinamento até CONCLUIDO via eventos AMQP e permitir consultas")
    void deveAtualizarAndamentoEConsultar() {
        SolicitacaoTreinamento sol = new SolicitacaoTreinamento(
                "TRN-ABCD1234", 1L, "CLASSIFICADOR_COMPETENCIA", "ds"
        );
        sol.setId(9L);
        sol.marcarComoEnfileirado();

        when(treinamentoRepository.findByProtocolo("TRN-ABCD1234")).thenReturn(Optional.of(sol));
        when(treinamentoRepository.findById(9L)).thenReturn(Optional.of(sol));
        when(treinamentoRepository.findAllByOrderBySolicitadoEmDescIdDesc()).thenReturn(List.of(sol));
        when(treinamentoRepository.save(any(SolicitacaoTreinamento.class))).thenAnswer(inv -> inv.getArgument(0));

        TreinamentoEventoAmqpListener listener = new TreinamentoEventoAmqpListener(treinamentoService);
        listener.receberEventoAndamento("""
                {
                  "protocolo": "TRN-ABCD1234",
                  "status": "CONCLUIDO",
                  "percentualProgresso": 100,
                  "mensagem": "Modelo finalizado",
                  "versaoModelo": "rf-v2.0",
                  "acuracia": 0.96
                }
                """);

        SolicitacaoTreinamentoResponseDTO consultado = treinamentoService.consultarPorProtocolo("TRN-ABCD1234");
        assertEquals(StatusTreinamento.CONCLUIDO, consultado.getStatus());
        assertEquals(100, consultado.getPercentualProgresso());
        assertEquals("rf-v2.0", consultado.getVersaoModeloGerada());
        assertEquals(0.96, consultado.getAcuraciaObtida());
        assertNotNull(consultado.getConcluidoEm());

        assertEquals(9L, treinamentoService.consultarPorId(9L).getId());
        assertEquals(1, treinamentoService.listarSolicitacoes().size());

        assertThrows(IllegalArgumentException.class, () -> listener.receberEventoAndamento("{json-invalido"));
        assertThrows(IllegalArgumentException.class, () -> treinamentoService.solicitarTreinamento(null));
        assertThrows(RecursoNaoEncontradoException.class, () -> treinamentoService.consultarPorProtocolo("INEXISTENTE"));
    }

    @Test
    @DisplayName("Deve validar topologia RabbitMQ durável com DLQ, Publisher persistente e Controller HTTP 202 Accepted")
    void deveValidarTopologiaPublisherEController() {
        RabbitMqTreinamentoConfig config = new RabbitMqTreinamentoConfig();
        DirectExchange ex = config.treinamentoExchange();
        DirectExchange dlx = config.deadLetterExchange();
        Queue qSol = config.filaSolicitacoesTreinamento();
        Queue qEv = config.filaEventosTreinamento();
        Queue qDlq = config.filaDeadLetterTreinamento();

        assertTrue(qSol.isDurable());
        assertEquals(RabbitMqTreinamentoConfig.EXCHANGE_DLX, qSol.getArguments().get("x-dead-letter-exchange"));
        assertNotNull(config.bindingSolicitacoes(qSol, ex));
        assertNotNull(config.bindingEventos(qEv, ex));
        assertNotNull(config.bindingDlq(qDlq, dlx));

        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        RabbitMqTreinamentoPublisherAdapter publisher = new RabbitMqTreinamentoPublisherAdapter(rabbitTemplate);
        publisher.publicarSolicitacaoTreinamento(
                new PublicadorTreinamentoAmqpPort.ComandoTreinamentoMl("TRN-1", "ML", "ds")
        );

        ArgumentCaptor<Message> msgCaptor = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate).send(
                eq(RabbitMqTreinamentoConfig.EXCHANGE_TREINAMENTO),
                eq(RabbitMqTreinamentoConfig.ROUTING_KEY_SOLICITAR),
                msgCaptor.capture()
        );
        assertEquals(MessageDeliveryMode.PERSISTENT, msgCaptor.getValue().getMessageProperties().getDeliveryMode());

        TreinamentoModeloService mockSvc = mock(TreinamentoModeloService.class);
        TreinamentoController controller = new TreinamentoController(mockSvc);
        when(mockSvc.solicitarTreinamento(any())).thenReturn(new SolicitacaoTreinamentoResponseDTO());
        when(mockSvc.listarSolicitacoes()).thenReturn(List.of());
        when(mockSvc.consultarPorId(1L)).thenReturn(new SolicitacaoTreinamentoResponseDTO());
        when(mockSvc.consultarPorProtocolo("TRN-1")).thenReturn(new SolicitacaoTreinamentoResponseDTO());
        when(mockSvc.reprocessarSolicitacoesEmContingencia()).thenReturn(2);

        assertEquals(HttpStatus.ACCEPTED, controller.solicitarTreinamento(new SolicitarTreinamentoRequestDTO()).getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarSolicitacoes().getStatusCode());
        assertEquals(HttpStatus.OK, controller.consultarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.OK, controller.consultarPorProtocolo("TRN-1").getStatusCode());
        assertEquals(2, controller.reprocessarContingencia().getBody().get("solicitacoesDespachadas"));
    }
}
