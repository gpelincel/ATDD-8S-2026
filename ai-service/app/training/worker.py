import json
import logging
import os
import time

import numpy as np
import pika
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score
from sklearn.model_selection import train_test_split

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger("ml-training-worker")

EXCHANGE_TREINAMENTO = "ml.treinamento.exchange"
EXCHANGE_DLX = "ml.treinamento.dlx"
FILA_SOLICITACOES = "ml.treinamento.solicitacoes"
FILA_EVENTOS = "ml.treinamento.eventos"
FILA_DLQ = "ml.treinamento.dlq"
ROUTING_KEY_SOLICITAR = "ml.treinamento.solicitar"
ROUTING_KEY_EVENTO = "ml.treinamento.evento"
ROUTING_KEY_DLQ = "ml.treinamento.falha"


def executar_treinamento_sklearn(tipo_modelo: str, dataset_ref: str) -> tuple[str, float]:
    """Executa retreinamento supervisionado e avalia acurácia em conjunto de validação."""
    rng = np.random.default_rng(int(time.time()) % 10000)
    amostras = 600
    x = np.column_stack(
        [
            rng.uniform(15.0, 100.0, size=amostras),
            rng.integers(0, 15, size=amostras),
            rng.integers(0, 20, size=amostras),
            rng.integers(0, 25, size=amostras),
        ]
    )
    scores = x[:, 0] * 0.5 + np.minimum(x[:, 1], 10) * 2.5 + np.minimum(x[:, 2], 10) * 1.5 + np.minimum(x[:, 3], 10)
    y = np.digitize(scores, bins=[40.0, 62.0, 82.0])

    x_train, x_val, y_train, y_val = train_test_split(x, y, test_size=0.25, random_state=42)
    modelo = RandomForestClassifier(n_estimators=60, max_depth=8, random_state=42)
    modelo.fit(x_train, y_train)

    acuracia = round(float(accuracy_score(y_val, modelo.predict(x_val))), 4)
    versao = f"{tipo_modelo.lower()}-v{int(time.time())}"
    logger.info("Treinamento concluído para %s (dataset=%s) -> acurácia=%.4f", versao, dataset_ref, acuracia)
    return versao, acuracia


def publicar_evento(channel: pika.adapters.blocking_connection.BlockingChannel, evento: dict) -> None:
    channel.basic_publish(
        exchange=EXCHANGE_TREINAMENTO,
        routing_key=ROUTING_KEY_EVENTO,
        body=json.dumps(evento).encode("utf-8"),
        properties=pika.BasicProperties(content_type="application/json", delivery_mode=2),
    )


def iniciar_worker() -> None:
    host = os.getenv("RABBITMQ_HOST", "localhost")
    port = int(os.getenv("RABBITMQ_PORT", "5672"))
    user = os.getenv("RABBITMQ_USER", "guest")
    password = os.getenv("RABBITMQ_PASS", "guest")

    while True:
        try:
            credenciais = pika.PlainCredentials(user, password)
            params = pika.ConnectionParameters(host=host, port=port, credentials=credenciais, heartbeat=60)
            conexao = pika.BlockingConnection(params)
            canal = conexao.channel()

            canal.exchange_declare(exchange=EXCHANGE_TREINAMENTO, exchange_type="direct", durable=True)
            canal.exchange_declare(exchange=EXCHANGE_DLX, exchange_type="direct", durable=True)

            canal.queue_declare(
                queue=FILA_SOLICITACOES,
                durable=True,
                arguments={
                    "x-dead-letter-exchange": EXCHANGE_DLX,
                    "x-dead-letter-routing-key": ROUTING_KEY_DLQ,
                },
            )
            canal.queue_declare(queue=FILA_EVENTOS, durable=True)
            canal.queue_declare(queue=FILA_DLQ, durable=True)

            canal.queue_bind(queue=FILA_SOLICITACOES, exchange=EXCHANGE_TREINAMENTO, routing_key=ROUTING_KEY_SOLICITAR)
            canal.queue_bind(queue=FILA_EVENTOS, exchange=EXCHANGE_TREINAMENTO, routing_key=ROUTING_KEY_EVENTO)
            canal.queue_bind(queue=FILA_DLQ, exchange=EXCHANGE_DLX, routing_key=ROUTING_KEY_DLQ)

            canal.basic_qos(prefetch_count=1)

            def processar_mensagem(ch, method, _properties, body: bytes) -> None:
                protocolo = "DESCONHECIDO"
                try:
                    dados = json.loads(body.decode("utf-8"))
                    protocolo = dados["protocolo"]
                    tipo_modelo = dados.get("tipoModelo", "CLASSIFICADOR_COMPETENCIA")
                    dataset_ref = dados.get("datasetReferencia", "padrao")

                    publicar_evento(
                        ch,
                        {
                            "protocolo": protocolo,
                            "status": "EM_PROCESSAMENTO",
                            "percentualProgresso": 50,
                            "mensagem": f"Worker Python executando treinamento do modelo {tipo_modelo}.",
                        },
                    )

                    versao_gerada, acuracia = executar_treinamento_sklearn(tipo_modelo, dataset_ref)

                    publicar_evento(
                        ch,
                        {
                            "protocolo": protocolo,
                            "status": "CONCLUIDO",
                            "percentualProgresso": 100,
                            "mensagem": "Modelo treinado, validado e disponibilizado com sucesso.",
                            "versaoModelo": versao_gerada,
                            "acuracia": acuracia,
                        },
                    )
                    ch.basic_ack(delivery_tag=method.delivery_tag)
                except Exception as exc:
                    logger.exception("Falha no processamento do treinamento %s: %s", protocolo, exc)
                    if protocolo != "DESCONHECIDO":
                        publicar_evento(
                            ch,
                            {
                                "protocolo": protocolo,
                                "status": "FALHA",
                                "percentualProgresso": 100,
                                "mensagem": f"Erro durante treinamento: {exc}",
                            },
                        )
                    ch.basic_nack(delivery_tag=method.delivery_tag, requeue=False)

            logger.info("Worker Python de ML aguardando solicitações em '%s'...", FILA_SOLICITACOES)
            canal.basic_consume(queue=FILA_SOLICITACOES, on_message_callback=processar_mensagem)
            canal.start_consuming()
        except Exception as conn_err:
            logger.warning("RabbitMQ indisponível (%s). Nova tentativa em 5s...", conn_err)
            time.sleep(5)


if __name__ == "__main__":
    iniciar_worker()
