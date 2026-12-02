# Proposta de Arquitetura de Software — Plataforma Inteligente de Educação Corporativa (Prova AF)

> **Status da Implementação Incremental (100% Concluída):**
> - ✅ **Rodada 1 (Concluída):** `RF01` (Cadastro e consulta de colaboradores e cursos) + `RF02` (Classificação de nível de competência via ML em Python) + `RNF01` (SLA <= 2s p95 com cache, timeouts e métricas para 300 usuários simultâneos), `RNF04` (Isolamento por Porta Anti-Corrupção e fallback resiliente) e `RNF05` (Baixo custo operacional).
> - ✅ **Rodada 2 (Concluída):** `RF03` (Recomendação personalizada de cursos com RAG sobre documentos institucionais em `modules/recomendacoes` + `POST /rag/recomendar`) + `RF04` (Agentes de IA para orientação e acompanhamento mediante autorização explícita em `modules/agentes` + `POST /agentes/coordenar`) + `RNF03` (*Policy Enforcement Point* com consentimento obrigatório, mascaramento automático de PII/LGPD e *allowlist* + *output guardrail* de ferramentas).
> - ✅ **Rodada 3 (Concluída):** `RF05` (Solicitação `202 Accepted` e acompanhamento de progresso de treinamento de modelos por ID/protocolo em `modules/treinamentos`) + `RNF02` (Topologia RabbitMQ com filas duráveis + DLQ + contingência local *Outbox* com reprocessamento automático `@Scheduled` e Worker Python AMQP `app.training.worker`).

---

## a) Organização arquitetural no código

### Escolha Arquitetural: **Alternativa A — Monólito Modular Híbrido**

Optou-se pela **Alternativa A (Monólito Modular Híbrido)**: manter todas as capacidades centrais de negócio, governança, segurança e persistência transacional em uma única aplicação modular **Spring Boot (Java 17)**, integrando-a a um **Serviço Especializado de IA em Python (FastAPI)** responsável por Machine Learning (`RF02`/`RF05`), RAG (`RF03`) e Agentes de IA (`RF04`), utilizando **REST** para operações interativas de baixa latência e **RabbitMQ** para processamento assíncrono e resiliente de treinamentos.

#### Estrutura de Módulos no Código

```text
ATDD-8S-2026/
├── src/main/java/com/gabrielpelincel/attd_project/   # Core de Negócio (Monólito Modular - Spring Boot)
│   ├── shared/                                       # Shared Kernel (Exceções globais, CacheConfig, NivelCompetencia)
│   └── modules/
│       ├── colaboradores/                            # [RF01] Gestão de colaboradores + ColaboradorPort (contrato público)
│       ├── cursos/                                   # [RF01] Catálogo corporativo + CursoCatalogoPort + legado preservado
│       ├── competencias/                             # [RF02/RNF01/RNF04] Avaliação ML + ClassificadorCompetenciaMlPort (ACL)
│       ├── recomendacoes/                            # [RF03/RNF03] Base documental institucional + MotorRagPort (ACL)
│       ├── agentes/                                  # [RF04/RNF03] Policy Enforcement Point (consentimento, PII e escopo) + OrquestradorAgenteIaPort
│       ├── treinamentos/                             # [RF05/RNF02] Gestão de jobs de treinamento + RabbitMQ durável/DLQ + Outbox contingência
│       └── (conquistas, ranking, recompensas)        # Módulos legados de gamificação preservados sem regressão
│
└── ai-service/                                       # Serviço Especializado de IA (Python 3.11 + FastAPI + Worker AMQP)
    └── app/
        ├── ml/                                       # [RF02] Classificador scikit-learn pré-aquecido em memória
        ├── rag/                                      # [RF03] Recuperação vetorial TF-IDF sobre documentos institucionais
        ├── agents/                                   # [RF04] Coordenador supervisionado de orientação e acompanhamento
        └── training/                                 # [RF05/RNF02] Worker RabbitMQ (pika + scikit-learn) com eventos de progresso
```

#### Justificativa Técnica pelos Cinco Critérios

1. **Modularidade:** O Core em Spring Boot é particionado verticalmente por capacidades de negócio (*Bounded Contexts*) dentro de `modules/`. Cada módulo encapsula seu próprio domínio (`domain`), persistência (`repository`), casos de uso (`service`) e exposição HTTP (`controller`), enquanto as capacidades cognitivas em Python ficam organizadas em submódulos coesos (`ml`, `rag`, `agents`, `training`) no ecossistema nativo de Ciência de Dados.
2. **Acoplamento:** O acoplamento interno entre módulos Java é minimizado por meio de **Portas Públicas de Módulo** (como `ColaboradorPort` e `CursoCatalogoPort`) e referências apenas por identificador (`colaboradorId`), evitando importação direta de entidades JPA ou repositórios entre módulos distintos. Na fronteira externa com Python, adota-se uma **Camada Anti-Corrupção (ACL)** (`ClassificadorCompetenciaMlPort` implementada por `PythonMlRestAdapter`), impedindo que contratos externos de IA vazem para o domínio de negócio.
3. **Escalabilidade:** A separação híbrida viabiliza escalabilidade assimétrica. O Core Java processa cadastros, consultas cacheadas (`@Cacheable`) e validações com baixíssimo consumo de recursos, suportando facilmente picos de leitura (`RNF01`), ao passo que cargas intensivas de CPU/RAM (inferência ML, busca vetorial RAG, execução de agentes e retreinamento de modelos) podem escalar horizontalmente no serviço Python de forma isolada.
4. **Manutenção:** Equipes podem atualizar hiperparâmetros, versões de modelos (`rf-competencias-v1.0.0`), pipelines de RAG ou prompts de agentes no `ai-service` sem recompilar, retestar ou reimplantar o Core transacional em Java (`RNF04`). Caso o serviço de IA entre em manutenção, o Core permanece 100% operacional para cadastros/consultas e conta com fallback determinístico resiliente.
5. **Complexidade Operacional:** Em comparação à Alternativa B (Microsserviços puros para Colaboradores, Cursos, Avaliações, Recomendações, Agentes e Treinamentos), o Monólito Modular Híbrido evita transações distribuídas (Sagas), duplicação de pipelines CI/CD, proliferação de bancos de dados e sobrecarga de observabilidade. Operar apenas um Core Java, um serviço Python unificado, PostgreSQL e RabbitMQ mantém custos de infraestrutura e esforço de sustentação plenamente compatíveis com uma equipe reduzida (`RNF05`).

---

## b) Representação da arquitetura com C4 (Nível 2 — Contêineres)

O diagrama C4 de Contêineres abaixo explicita as aplicações, serviços especializados de IA (ML, RAG e Agentes), bancos de dados, mensageria e os **limites de implantação** da solução:

```mermaid
flowchart TB
    Colaborador(["👤 Colaborador / Gestor\n[Person]\nRealiza avaliações, consulta cursos,\nautoriza agentes e acompanha treinamentos"])

    subgraph BoundaryPlataforma ["Limite do Sistema: Plataforma Inteligente de Educação Corporativa"]

        subgraph DeployWeb ["Limite de Implantação: Camada de Apresentação"]
            SPA["🖥️ Aplicação Web SPA\n[Container: Vue.js 3 / Vite]\nInterface de autoatendimento, recomendações\ne acompanhamento de evolução"]
        end

        subgraph DeployCore ["Limite de Implantação: Nó de Negócio (Java)"]
            CoreAPI["⚙️ Core de Negócio — Monólito Modular\n[Container: Java 17 / Spring Boot]\nMódulos: Colaboradores, Cursos, Competências,\nRecomendações, Governança de Agentes e Treinamentos\n(Cache em memória + Controle de Acesso/PII)"]
        end

        subgraph DeployIA ["Limite de Implantação: Subsistema Inteligente (Python)"]
            AIService["🧠 AI & Cognitive Service\n[Container: Python 3.11 / FastAPI]\n• Motor ML de Classificação (scikit-learn)\n• Motor RAG de Recomendação\n• Orquestrador de Agentes de IA"]
            MLWorker["🔧 Worker de Treinamento ML\n[Container: Python 3.11 / Consumer AMQP]\nExecuta jobs pesados de treinamento e\npublica progresso/conclusão"]
        end

        subgraph DeployDados ["Limite de Implantação: Persistência e Mensageria"]
            Postgres[("🗄️ Banco Relacional Corporativo\n[Container: PostgreSQL 15]\nColaboradores, cursos, avaliações,\nautorizações LGPD e estado de treinamentos")]
            RagStore[("📚 Base Institucional & Índice Vetorial\n[Container: PostgreSQL pgvector / Docs]\nDocumentos institucionais, trilhas\ne embeddings para consulta RAG")]
            RabbitMQ[["📨 Broker de Mensageria\n[Container: RabbitMQ]\nFilas duráveis: ml.treinamento.solicitacoes,\nml.treinamento.eventos e DLQ"]]
        end
    end

    Colaborador -- "Acessa interface\n[HTTPS]" --> SPA
    SPA -- "Consome API de negócio\n[REST / JSON]" --> CoreAPI

    CoreAPI -- "Lê e persiste dados transacionais\n[JDBC / JPA]" --> Postgres
    CoreAPI -- "Classifica competência (RF02),\nsolicita RAG (RF03) e aciona Agentes\nautorizados (RF04) [REST / JSON]" --> AIService

    AIService -- "Recupera trechos de documentos\ninstitucionais (RAG) [SQL / Vetorial]" --> RagStore
    AIService -- "Consulta ferramentas permitidas\npelo escopo do usuário [REST Interno]" --> CoreAPI

    CoreAPI -- "Publica solicitações de treinamento\nde modelos (RF05 / RNF02) [AMQP]" --> RabbitMQ
    RabbitMQ -- "Entrega jobs de treinamento\nassíncronos [AMQP]" --> MLWorker
    MLWorker -- "Lê dados consolidados e salva\nartefatos de modelo [SQL / Storage]" --> Postgres
    MLWorker -- "Notifica progresso e conclusão\nde treinamento (RF05) [AMQP]" --> RabbitMQ
    RabbitMQ -- "Atualiza status de treinamento\nno Core [AMQP]" --> CoreAPI

    classDef person fill:#08427b,stroke:#052e56,color:#fff
    classDef container fill:#1168bd,stroke:#0b4884,color:#fff
    classDef aiContainer fill:#2b7a78,stroke:#17252a,color:#fff
    classDef db fill:#438dd5,stroke:#2e6295,color:#fff
    classDef broker fill:#d97706,stroke:#92400e,color:#fff

    class Colaborador person
    class SPA,CoreAPI container
    class AIService,MLWorker aiContainer
    class Postgres,RagStore db
    class RabbitMQ broker
```

---

## c) Comunicação arquitetural (REST vs. RabbitMQ)

A escolha do protocolo de comunicação em cada interação foi definida com base na natureza síncrona/interativa versus assíncrona/durável da operação:

| Interação | Mecanismo | Requisitos | Tempo de Processamento | Resposta Imediata? | Desacoplamento e Tratamento de Falhas |
|-----------|-----------|------------|------------------------|--------------------|---------------------------------------|
| **SPA Web ↔ Core Spring Boot** (Cadastro/consulta de colaboradores, cursos e status) | **REST (JSON)** | `RF01`, `RF05` | Baixo (`5ms` a `80ms`) | **Sim** (feedback visual imediato na UI) | Validação síncrona HTTP (`400`/`404`), transações ACID locais no PostgreSQL. |
| **Core Spring Boot → AI Service (`/ml/classificar`)** (Inferência online de competência) | **REST (JSON)** | `RF02`, `RNF01`, `RNF04` | Baixíssimo (`< 20ms` com modelo em RAM) | **Sim** (SLA de `95% <= 2s` sob 300 usuários) | Desacoplado por Porta ACL (`ClassificadorCompetenciaMlPort`), timeout estrito (`1,2s`), cache `@Cacheable` para leituras repetidas e **fallback local resiliente** se o Python falhar. |
| **Core Spring Boot → AI Service (`/rag/recomendar`)** (Recomendação personalizada por RAG) | **REST (JSON)** | `RF03`, `RNF04` | Curto/Médio (`100ms` a `1.5s`) | **Sim** (usuário aguarda lista de cursos na tela) | Timeout controlado; em caso de falha do serviço RAG, o Core aplica degradação graciosa recomendando cursos ativos da mesma trilha/nível no catálogo local. |
| **Core Spring Boot ↔ AI Service (`/agentes/orientar`)** (Coordenação de atividades por Agentes) | **REST (JSON)** | `RF04`, `RNF03` | Médio (`300ms` a `1.8s`) | **Sim** (orientação interativa mediada) | Core valida previamente autorização explícita (`RNF03`) e envia contexto anonimizado/restrito; falhas retornam erro controlado sem expor dados internos. |
| **Core Spring Boot ↔ Worker ML Python** (Solicitação e progresso de treinamento de modelos) | **RabbitMQ (AMQP)** | `RF05`, `RNF02`, `RNF04` | Alto / Longo (segundos a vários minutos) | **Não** (retorna `202 Accepted` com protocolo para polling/consulta) | **Desacoplamento temporal total**: filas duráveis retêm pedidos quando o serviço de ML está offline (`RNF02`), combinadas com persistência prévia no banco (Outbox/Contingência), confirmação explícita (`ACK`), retries com *backoff* e *Dead-Letter Queue* (`DLQ`) para falhas definitivas. |

---

## d) Requisitos arquiteturalmente significativos — ASRs

Foram selecionados **três ASRs** da tabela de requisitos pelo alto impacto estrutural que exercem sobre a arquitetura:

1. **RNF01 — *"Responder a 95% das consultas de classificação em até 2 segundos, sob carga de 300 usuários simultâneos"***
   - **Influência na integração e infraestrutura:** Determinou o uso de comunicação direta **REST** (evitando latência extra de enfileiramento para leitura online), pré-carregamento do modelo `RandomForest` em memória RAM no startup do container Python (inferência `< 5ms`), configuração de *timeouts* agressivos no cliente HTTP do Spring Boot (`connectTimeout = 400ms`, `readTimeout = 1200ms` para impedir exaustão de *threads*), cache em memória (`@Cacheable` em `CacheConfig`) para consultas recorrentes, índice composto no banco (`idx_avaliacao_colaborador_data`) e telemetria de SLA via `Timer` do Micrometer/Prometheus.

2. **RNF02 — *"Continuar aceitando solicitações de treinamento quando o serviço de ML estiver temporariamente indisponível"***
   - **Influência na integração e organização assíncrona:** Inviabilizou o uso de chamadas REST síncronas diretas para o treinamento de modelos e motivou diretamente a introdução do **RabbitMQ** com filas duráveis e persistência transacional do status inicial da solicitação no Core (`RF05`). Assim, mesmo que o container Python de ML esteja desligado ou em atualização, o Core registra o pedido, publica (ou agenda reenvio via *Outbox*) e devolve protocolo de acompanhamento ao usuário sem perda de requisições.

3. **RNF03 — *"Proteger os dados pessoais e controlar o acesso dos agentes às informações e ferramentas"***
   - **Influência na segurança e governança arquitetural:** Determinou que os Agentes de IA em Python **nunca acessem o banco corporativo diretamente** nem sejam invocados direto pelo navegador. Todo acionamento passa pelo módulo de governança no Core Spring Boot (*Policy Enforcement Point*), que verifica o consentimento explícito do colaborador (`autorizacaoAgenteIa` para `RF04`), aplica minimização/mascaramento de dados pessoais (LGPD — omitindo e-mail e atributos sensíveis no prompt/contexto) e restringe as ferramentas disponíveis aos agentes por uma lista branca (*allowlist*) auditada.

---

## e) Registro da decisão arquitetural — ADR

### ADR-002 — Adoção de Monólito Modular Híbrido com Serviço Python de IA e Mensageria RabbitMQ

| Campo | Descrição |
|:------|:----------|
| **Título** | ADR-002 — Arquitetura de Monólito Modular Híbrido para Plataforma Corporativa com ML, RAG e Agentes de IA |
| **Status** | Aceito — 01/12/2026 |
| **Contexto** | A empresa de educação corporativa possui equipe técnica reduzida e orçamento controlado (`RNF05`), mas precisa integrar funcionalidades transacionais de negócio (`RF01`) a recursos avançados de IA em Python — classificação por ML sob alta concorrência e baixa latência (`RF02`, `RNF01`), recomendação via RAG (`RF03`), agentes autônomos com controle estrito de privacidade e autorização (`RF04`, `RNF03`) e treinamento resiliente a falhas (`RF05`, `RNF02`), preservando a evolução independente da camada de IA (`RNF04`). |
| **Decisão** | Adotar a **Alternativa A (Monólito Modular Híbrido)**: estruturar os domínios centrais de negócio e governança em módulos desacoplados por portas dentro de uma única aplicação **Spring Boot (Java)**, extraindo exclusivamente as cargas de IA (ML, RAG e Agentes) para um serviço especializado em **Python (FastAPI + Worker)** integrado via **REST** (operações interativas com timeout e fallback) e **RabbitMQ** (treinamento assíncrono tolerante a indisponibilidade). |
| **Justificativa** | Maximiza a produtividade e reduz drasticamente o custo operacional em relação a uma malha completa de microsserviços (`RNF05`), mantém consistência transacional e governança centralizada de segurança/LGPD sobre os agentes (`RNF03`), permite utilizar o ecossistema nativo Python para IA com deploy independente sem afetar cadastros e consultas (`RNF04`), e atende simultaneamente ao SLA de 2s na inferência (`RNF01`) e à absorção de falhas no treinamento (`RNF02`). |
| **Consequência / Trade-off** | **Positiva:** Baixa complexidade de infraestrutura, fronteiras de código limpas e alta resiliência operacional. **Trade-off:** Os módulos internos de negócio no Spring Boot compartilham o mesmo processo e ciclo de implantação (exigindo disciplina arquitetural no uso de *Ports* para evitar acoplamento acidental no banco relacional), e a coexistência de duas stacks tecnológicas (Java + Python) demanda contratos de integração (JSON/AMQP) bem versionados. |

---

<details>
<summary><strong>Histórico Arquitetural Anterior — Desafio 1 (ADR-001: Evolução Inicial do Legado de Gamificação)</strong></summary>

### ADR-001 — Evolução do Core de Monólito em Camadas para Monólito Modular

- **Contexto:** Evolução inicial do MVP de gamificação preservando o legado da AC1 (`Aluno`, `Ranking`, `Conquistas`, `Recompensas`) em Java/Spring Boot e PostgreSQL.
- **Decisão:** Organizar o Core por capacidades de negócio em módulos isolados por interfaces de fronteira (`RankingDataProvider`), preparando base evolutiva sem overengineering.

</details>
