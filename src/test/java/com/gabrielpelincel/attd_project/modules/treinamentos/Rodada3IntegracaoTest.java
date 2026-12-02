package com.gabrielpelincel.attd_project.modules.treinamentos;

import com.gabrielpelincel.attd_project.modules.treinamentos.domain.StatusTreinamento;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitacaoTreinamentoResponseDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.dto.SolicitarTreinamentoRequestDTO;
import com.gabrielpelincel.attd_project.modules.treinamentos.integration.TreinamentoEventoAmqpListener;
import com.gabrielpelincel.attd_project.modules.treinamentos.service.TreinamentoModeloService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.rabbitmq.host=127.0.0.1",
        "spring.rabbitmq.port=59998",
        "spring.rabbitmq.connection-timeout=150",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
@DisplayName("Integração Rodada 3: RF05 (Acompanhamento de Treinamentos) + RNF02 (Aceitação com ML/Broker Indisponível)")
class Rodada3IntegracaoTest {

    @Autowired
    private TreinamentoModeloService treinamentoService;

    @Autowired
    private TreinamentoEventoAmqpListener eventoAmqpListener;

    @Test
    @DisplayName("Deve continuar aceitando solicitações quando ML/RabbitMQ estiver indisponível (RNF02) e permitir acompanhar evolução até conclusão (RF05)")
    void deveAceitarComServicoIndisponivelEPermitirAcompanhamentoCompleto() {
        // RNF02: Mesmo sem broker/worker ML ativos na porta 59998, a solicitação é aceita e persistida sem erro
        SolicitacaoTreinamentoResponseDTO solicitada = treinamentoService.solicitarTreinamento(
                new SolicitarTreinamentoRequestDTO(1L, "CLASSIFICADOR_COMPETENCIA", "avaliacoes-2026-h2")
        );

        assertNotNull(solicitada.getId());
        assertNotNull(solicitada.getProtocolo());
        assertEquals(StatusTreinamento.ACEITO_CONTINGENCIA, solicitada.getStatus());

        // RF05: Usuário acompanha evolução intermediária (50%)
        eventoAmqpListener.receberEventoAndamento(String.format("""
                {
                  "protocolo": "%s",
                  "status": "EM_PROCESSAMENTO",
                  "percentualProgresso": 50,
                  "mensagem": "Validação cruzada em andamento no worker Python"
                }
                """, solicitada.getProtocolo()));

        SolicitacaoTreinamentoResponseDTO emAndamento =
                treinamentoService.consultarPorProtocolo(solicitada.getProtocolo());
        assertEquals(StatusTreinamento.EM_PROCESSAMENTO, emAndamento.getStatus());
        assertEquals(50, emAndamento.getPercentualProgresso());

        // RF05: Conclusão final do treinamento (100%)
        eventoAmqpListener.receberEventoAndamento(String.format("""
                {
                  "protocolo": "%s",
                  "status": "CONCLUIDO",
                  "percentualProgresso": 100,
                  "mensagem": "Modelo retreinado com sucesso",
                  "versaoModelo": "rf-competencias-v2.1.0",
                  "acuracia": 0.945
                }
                """, solicitada.getProtocolo()));

        SolicitacaoTreinamentoResponseDTO concluida = treinamentoService.consultarPorId(solicitada.getId());
        assertEquals(StatusTreinamento.CONCLUIDO, concluida.getStatus());
        assertEquals(100, concluida.getPercentualProgresso());
        assertEquals("rf-competencias-v2.1.0", concluida.getVersaoModeloGerada());
        assertEquals(0.945, concluida.getAcuraciaObtida());
        assertNotNull(concluida.getConcluidoEm());
    }
}
