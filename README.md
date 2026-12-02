# Educação Continuada Gamificada & Plataforma Corporativa Inteligente (AF)

## Arquitetura da Prova AF — Plataforma Inteligente de Educação Corporativa

Esta solução evolui o projeto para uma **Arquitetura de Monólito Modular Híbrida (Alternativa A)** integrando o Core de negócio em **Java 17 / Spring Boot** a um serviço especializado de Inteligência Artificial em **Python / FastAPI** (Machine Learning, RAG e Agentes de IA) e mensageria assíncrona com **RabbitMQ**.

👉 **Documentação Arquitetural Completa (Comando da Questão — Itens `a`, `b`, `c`, `d` e `e`, Diagrama C4 de Contêineres, Matriz REST vs. RabbitMQ, ASRs e ADR-002):**
- **[docs/arquitetura/README.md](docs/arquitetura/README.md)**

### Progresso da Implementação Incremental (em lotes)

| Rodada | Requisitos | Status | Principais Entregas no Código |
|:-------|:-----------|:-------|:------------------------------|
| **Rodada 1** | `RF01`, `RF02` (+ `RNF01`, `RNF04`, `RNF05`) | ✅ **Concluído** | Módulos `colaboradores` (`/api/colaboradores`), catálogo corporativo em `cursos` (`/api/cursos`), módulo `competencias` (`/api/competencias`) com Porta Anti-Corrupção (`ClassificadorCompetenciaMlPort`), cache `@Cacheable`, timeouts `< 1.2s`, fallback resiliente e serviço Python `ai-service` (`POST /ml/classificar` com scikit-learn). |
| **Rodada 2** | `RF03`, `RF04` (+ `RNF03`) | ✅ **Concluído** | Módulo `recomendacoes` (`/api/recomendacoes`) com base de documentos institucionais e integração RAG (`POST /rag/recomendar` com TF-IDF/similaridade); módulo `agentes` (`/api/agentes/orientacoes`) com `PoliticaSegurancaAgenteService` exigindo autorização explícita (`PATCH /api/colaboradores/{id}/autorizacao-agente-ia`), mascaramento de PII (CPF/e-mail/telefone) e *allowlist* + *output guardrail* de ferramentas. |
| **Rodada 3** | `RF05` (+ `RNF02`) | ✅ **Concluído** | Módulo `treinamentos` (`POST /api/treinamentos` retornando `202 Accepted`, `GET /api/treinamentos/{id}` e `/protocolos/{protocolo}`) com topologia RabbitMQ durável + DLQ (`RabbitMqTreinamentoConfig`), contingência local *Outbox* com reenvio agendado (`@Scheduled`) quando o serviço/broker ML está indisponível, consumidor de eventos AMQP (`TreinamentoEventoAmqpListener`) e Worker Python (`ai-service/app/training/worker.py`). |

### Principais Endpoints da Plataforma Corporativa (Spring Boot Core)

- **Colaboradores (`RF01` / `RF04`):** `POST /api/colaboradores`, `GET /api/colaboradores`, `GET /api/colaboradores/{id}`, `PATCH /api/colaboradores/{id}/autorizacao-agente-ia`
- **Cursos Corporativos (`RF01`):** `POST /api/cursos`, `GET /api/cursos`, `GET /api/cursos/{id}`
- **Competências & ML (`RF02` / `RNF01` / `RNF04`):** `POST /api/competencias/classificar`, `GET /api/competencias/colaboradores/{colaboradorId}`, `GET /api/competencias/colaboradores/{colaboradorId}/historico`
- **Recomendações por RAG (`RF03` / `RNF03`):** `POST /api/recomendacoes/documentos`, `GET /api/recomendacoes/documentos`, `POST /api/recomendacoes/colaboradores/{colaboradorId}`, `GET /api/recomendacoes/colaboradores/{colaboradorId}`
- **Agentes de IA Governados (`RF04` / `RNF03`):** `POST /api/agentes/orientacoes`, `GET /api/agentes/colaboradores/{colaboradorId}/orientacoes`
- **Treinamentos Assíncronos de ML (`RF05` / `RNF02`):** `POST /api/treinamentos`, `GET /api/treinamentos`, `GET /api/treinamentos/{id}`, `GET /api/treinamentos/protocolos/{protocolo}`, `POST /api/treinamentos/contingencia/reprocessar`

### Como Executar Toda a Plataforma com Docker

Na raiz do projeto, execute apenas:

```bash
docker compose up --build
```

Serviços disponibilizados automaticamente:
- **Core API (Spring Boot + Swagger UI):** `http://localhost:8080/swagger-ui.html`
- **AI & Cognitive Service (Python FastAPI Docs):** `http://localhost:8000/docs`
- **Frontend Web (Vue 3):** `http://localhost:5173`
- **RabbitMQ Management (`admin` / `admin`):** `http://localhost:15672`
- **pgAdmin (`admin@admin.com` / `admin`):** `http://localhost:5050`
- **Prometheus / Grafana (`admin` / `admin`):** `http://localhost:9090` / `http://localhost:3000`

---

## Histórico Legado (AC1) — Descrição do Estudo de Caso Inicial

Uma determinada plataforma vende cursos online e EAD no modelo de assinaturas. O
aluno paga um valor mensal e tem acesso a um conjunto de cursos para assinatura
básica. A cada curso terminado e com média acima de 7,0, o aluno tem direito a
realização de mais 3 cursos. O aluno que escrever mais tópicos no fórum e ajudar outros
participantes com seus comentários, ganha um curso no final do mês. Quando o aluno
conquistar 12 cursos, seu plano de assinatura passa a ser “Premium” e ele passa a
receber voucher para participar de projetos reais, durante os cursos, e receber 3 moedas,
que podem ser convertidas em conhecimento (novos cursos), acumular ou receber por
criptomoeda.

## User Stories (US)

* **US1 (por Pedro Henrique Santana):** COMO Aluno do nível básico, QUERO que minha assinatura seja alterada para
  “Premium” automaticamente quando conquistar os 12 cursos PARA ter acesso ao recebimento dos vouchers e moedas.
* **US2 (por Gabriel Pelincel Ramalho):** COMO Aluno do nível Premium, QUERO usar minhas moedas PARA comprar novos
  cursos.

### US Escolhida

A User Story escolhida para o detalhamento BDD e TDD foi a **US1** (elaborada por Pedro Henrique Santana):

> *COMO Aluno do nível básico, QUERO que minha assinatura seja alterada para “Premium” automaticamente quando conquistar
os 12 cursos PARA ter acesso ao recebimento dos vouchers e moedas.*

---

## BDD - Scenarios (Critérios de Aceitação) e Evidências TDD

### Cenário 1: Receber moedas como Premium

**Redigido por:** Pedro Henrique Santana

* **Dado** que o aluno possui 11 cursos conquistados
* **E** possui assinatura básica
* **Quando** conquistar mais 1 curso
* **Então** terá sua assinatura alterada
* **E** receber 3 moedas

#### 🔴🟢🔵 Evidências TDD (RGB) - Cenário 1

* **Teste Unitário:**

````
@Test
    public void deveMudarParaPremiumEGanharTresMoedasAoAtingirDozeCursos() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(11);
        aluno.setMoedas(0);

        aluno.conquistarCurso();

        assertEquals(12, aluno.getCursosConquistados(), "Deve contabilizar o 12º curso");
        assertEquals("Premium", aluno.getAssinatura(), "A assinatura deve mudar para Premium");
        assertEquals(3, aluno.getMoedas(), "O aluno deve ganhar 3 moedas");
    }
````

* **RED (Teste Falhando):**
  ![img.png](docs/imgs/img_1_1.png)

* **GREEN (Teste Passando):**
  ![img.png](docs/imgs/img_1_2.png)

* **BLUE (Refatoração e 100% de Cobertura):**
  Teste Refatorado para maior cobertura:

```
@Test
    public void deveMudarParaPremiumEGanharTresMoedasAoAtingirDozeCursos() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(10);
        aluno.setMoedas(0);

        aluno.conquistarCurso();
        assertEquals(11, aluno.getCursosConquistados(), "Deve contabilizar o 11º curso");
        assertEquals("Básica", aluno.getAssinatura(), "Deve continuar com assinatura Básica");
        assertEquals(0, aluno.getMoedas(), "Não deve ganhar moedas ainda");

        aluno.conquistarCurso();
        assertEquals(12, aluno.getCursosConquistados(), "Deve contabilizar o 12º curso");
        assertEquals("Premium", aluno.getAssinatura(), "A assinatura deve mudar para Premium");
        assertEquals(3, aluno.getMoedas(), "O aluno deve ganhar 3 moedas");

        aluno.conquistarCurso();
        assertEquals(13, aluno.getCursosConquistados(), "Deve contabilizar o 13º curso");
        assertEquals("Premium", aluno.getAssinatura(), "Deve se manter Premium");
        assertEquals(3, aluno.getMoedas(), "Não deve ganhar moedas duplicadas ao passar de 12 cursos");
    }
```

![img.png](docs/imgs/img_1_3.png)
![img.png](docs/imgs/img_1_4.png)

---

### Cenário 2: Tornar-se Premium ao completar cursos

**Redigido por:** Pedro Henrique Santana

* **Dado** que o aluno possui 11 cursos conquistados
* **E** possui assinatura básica
* **Quando** conquistar mais 1 curso
* **Então** deverá possuir 12 cursos
* **E** sua assinatura deverá ser alterada
* **E** deve possuir acesso ao recebimento dos voucher

#### 🔴🟢🔵 Evidências TDD (RGB) - Cenário 2

* **Teste Unitário:**

````
@Test
    public void deveAlterarAssinaturaELiberarAcessoAVouchersAoAtingirDozeCursos() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(11);
        aluno.setAcessoVouchers(false);

        aluno.conquistarCurso();

        assertEquals(12, aluno.getCursosConquistados());
        assertEquals("Premium", aluno.getAssinatura());
        assertTrue(aluno.isAcessoVouchers(), "O aluno deveria ter acesso aos vouchers");
    }
````

* **RED (Teste Falhando):**
  ![img.png](docs/imgs/img_2_1.png)

* **GREEN (Teste Passando):**
  ![img.png](docs/imgs/img_2_2.png)

* **BLUE (Refatoração e 100% de Cobertura):**
  Teste Refatorado para maior cobertura:

```
@Test
    public void deveAlterarAssinaturaELiberarAcessoAVouchersAoAtingirDozeCursos() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(10);
        aluno.setAcessoVouchers(false);

        aluno.conquistarCurso();
        assertFalse(aluno.isAcessoVouchers(), "Ainda não deve ter acesso a vouchers com 11 cursos");

        aluno.conquistarCurso();
        assertEquals(12, aluno.getCursosConquistados());
        assertEquals("Premium", aluno.getAssinatura());
        assertTrue(aluno.isAcessoVouchers(), "Deve possuir acesso ao recebimento dos voucher");

        aluno.conquistarCurso();
        assertEquals(13, aluno.getCursosConquistados());
        assertTrue(aluno.isAcessoVouchers());
    }
```

![img.png](docs/imgs/img_2_3.png)
![img.png](docs/imgs/img_2_4.png)
---

### Cenário 3: Receber voucher e acesso a projetos reais

**Redigido por:** Gabriel Pelincel Ramalho

* **Dado** que o aluno possui 11 cursos conquistados
* **E** possui assinatura básica
* **Quando** conquistar mais 1 curso
* **Então** terá sua assinatura alterada
* **E** receber 1 voucher
* **E** ter acesso a projetos reais, durante os cursos

#### 🔴🟢🔵 Evidências TDD (RGB) - Cenário 3

* **Teste Unitário:**

````
@Test
    public void deveReceberUmVoucherEAcessoAProjetosReaisAoTornarPremium() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(11);
        aluno.setVouchers(0);

        aluno.conquistarCurso();

        assertEquals("Premium", aluno.getAssinatura(), "A assinatura deveria ser Premium");
        assertEquals(1, aluno.getVouchers(), "O aluno deveria ter recebido 1 voucher");
        assertTrue(aluno.isAcessoProjetosReais(), "O aluno deveria ter acesso a projetos reais");
    }
````

* **RED (Teste Falhando):**
  ![img_1.png](docs/imgs/img_1.png)


* **GREEN (Teste Passando):**
  ![img_2.png](docs/imgs/img_2.png)


* **BLUE (Refatoração e 100% de Cobertura):**

Teste Refatorado para garantir maior cobertura:

````
@Test
    public void deveReceberUmVoucherEAcessoAProjetosReaisAoTornarPremium() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(10);
        aluno.setVouchers(0);
        aluno.setMoedas(0);
        aluno.setAcessoVouchers(false);

        aluno.setAcessoProjetosReais(false);

        aluno.conquistarCurso();

        aluno.conquistarCurso();

        aluno.conquistarCurso();

        assertEquals(13, aluno.getCursosConquistados());
        assertEquals("Premium", aluno.getAssinatura());
        assertTrue(aluno.isAcessoProjetosReais());
    }
````

![img_3.png](docs/imgs/img_3.png)
![img_4.png](docs/imgs/img_4.png)
---

### Cenário 4: Resgatar voucher em projeto real

**Redigido por:** Gabriel Pelincel Ramalho

* **Dado** que o aluno possui 11 cursos conquistados
* **E** possui assinatura básica
* **Quando** conquistar mais 1 curso
* **Então** terá sua assinatura alterada
* **E** receber 1 voucher
* **E** resgatar 1 voucher em 1 projeto real

#### 🔴🟢🔵 Evidências TDD (RGB) - Cenário 4

* **Teste Unitário:**

````
@Test
    public void devePermitirResgateDeVoucherEmProjetoRealAposTornarPremium() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(11);
        aluno.setVouchers(0);

        aluno.conquistarCurso();

        ProjetoReal projeto = new ProjetoReal();
        aluno.resgatarVoucher(projeto);

        assertEquals("Premium", aluno.getAssinatura());
        assertEquals(0, aluno.getVouchers(), "O voucher deveria ter sido descontado");
        assertTrue(projeto.isVoucherAplicado(), "O projeto deveria estar com o voucher aplicado");
    }
````

* **RED (Teste Falhando):**
  ![img.png](docs/imgs/img4_1.png)


* **GREEN (Teste Passando):**
  ![img.png](docs/imgs/img4_2.png)


* **BLUE (Refatoração e 100% de Cobertura):**

Teste Refatorado para garantir maior cobertura:

````
@Test
    public void devePermitirResgateDeVoucherEmProjetoRealAposTornarPremium() {
        Aluno aluno = new Aluno();
        aluno.setAssinatura("Básica");
        aluno.setCursosConquistados(11);
        aluno.setVouchers(0);

        ProjetoReal projetoSemSaldo = new ProjetoReal();
        ProjetoReal projetoComSaldo = new ProjetoReal();

        aluno.resgatarVoucher(projetoSemSaldo);
        assertFalse(projetoSemSaldo.isVoucherAplicado(), "Não deve aplicar voucher se não tiver saldo");

        aluno.conquistarCurso();

        aluno.resgatarVoucher(projetoComSaldo);

        assertEquals("Premium", aluno.getAssinatura(), "A assinatura deveria ser Premium");
        assertEquals(0, aluno.getVouchers(), "O voucher deveria ter sido descontado");
        assertTrue(projetoComSaldo.isVoucherAplicado(), "O voucher deveria ter sido aplicado no projeto");
    }
````

![img_1.png](docs/imgs/img4_3.png)
![img.png](docs/imgs/img4_4.png)

## Evidências:

* H2 rodando:<br><br>
  ![img.png](docs/imgs/h2.png)
* Swagger rodando:<br><br>
  ![img.png](docs/imgs/swagger.png)
* PgAdmin rodando:<br><br>
  ![img_1.png](docs/imgs/pgadmin.png)
* Frontend:<br><br>
  ![img.png](docs/imgs/frontend.png)