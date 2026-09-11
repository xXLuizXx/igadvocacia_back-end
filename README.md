# igAdvocacia — Back-end

API REST para **acompanhamento do andamento processual de processos que tramitam no eproc**,
voltada a um escritório de advocacia. O sistema centraliza os processos do escritório,
controla **prazos** e **audiências** e envia **notificações proativas** ao advogado
responsável quando uma data se aproxima.

> Projeto em construção, desenvolvido como exercício de estudo de back-end com Spring Boot.
> Hoje o repositório contém a base de **usuários + autenticação JWT**; os módulos de
> processos, prazos, audiências e notificações estão descritos aqui como visão de produto
> e roadmap (ver [Status atual](#status-atual)).

---

## Sumário

- [O problema](#o-problema)
- [Visão do sistema](#visão-do-sistema)
- [Como funciona](#como-funciona)
  - [Notificações](#notificações)
  - [Painel](#painel)
- [Conceitos de domínio](#conceitos-de-domínio)
- [Integração com dados oficiais (eproc / CNJ)](#integração-com-dados-oficiais-eproc--cnj)
- [Arquitetura](#arquitetura)
- [Stack](#stack)
- [Segurança e perfis de acesso](#segurança-e-perfis-de-acesso)
- [Status atual](#status-atual)
- [Como rodar](#como-rodar)
- [Endpoints](#endpoints)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Testes](#testes)
- [Roadmap](#roadmap)

---

## O problema

O advogado acompanha dezenas ou centenas de processos ao mesmo tempo. Perder um **prazo
processual** ou esquecer uma **audiência** tem consequências graves (preclusão, revelia,
sanções). As ferramentas oficiais do eproc mostram essa informação processo a processo,
mas não empurram um aviso antecipado e consolidado para quem precisa agir.

O igAdvocacia resolve isso concentrando os compromissos de todos os processos do escritório
em um só lugar e avisando **antes** do vencimento.

## Visão do sistema

- **Cadastro de processos** do escritório, com número CNJ, tribunal/vara, cliente, parte
  contrária, observações do processo e advogado responsável.
- **Controle de prazos**: cada prazo tem descrição, processo vinculado, advogado
  responsável e **data de vencimento** (informada pelo advogado).
- **Controle de audiências**: tipo, processo, local/link e data-hora.
- **Notificações automáticas** por **e-mail** e **WhatsApp** conforme a data se aproxima.
- **Painel web** para consultar processos, prazos e audiências, com visão de agenda e
  filtros por período, status e responsável.
- **Perfis de acesso** (advogado, secretaria, administrador) dentro de um único escritório.

## Como funciona

1. A secretaria ou o advogado cadastra o processo e seus prazos/audiências.
2. Um **job agendado** roda periodicamente e seleciona os prazos e audiências cuja data
   cai dentro das **janelas de antecedência** configuradas (ex.: 10, 5, 3, 1 e 0 dias
   antes).
3. Para cada item selecionado, o sistema dispara uma notificação ao advogado responsável
   pelos canais habilitados, evitando reenvio do mesmo aviso para a mesma janela.
4. O advogado acompanha tudo pelo painel e marca prazos/audiências como concluídos.

### Notificações

**Canais:** e-mail e WhatsApp (via provedor de API — ex.: WhatsApp Business Cloud API,
Twilio ou Z-API). O advogado pode habilitar/desabilitar cada canal.

**Exemplos de mensagem:**

> Senhor(a) advogado(a) **Fulano de Tal**, faltam **5 dias** para o vencimento do prazo
> **"Contestação"** no processo **5001234-56.2025.4.04.7000**.

> Senhor(a) advogado(a) **Fulano de Tal**, a audiência do processo
> **5001234-56.2025.4.04.7000** acontecerá em **12/09/2026 às 14h00**.

### Painel

Front-end (repositório separado) consome esta API. Funcionalidades previstas:

- Agenda de prazos e audiências (dia / semana / mês).
- Lista de processos com próximos compromissos.
- Filtros por responsável, período, tribunal e status.
- Marcação de prazo/audiência como cumprido.
- Configuração de canais e janelas de notificação.

## Conceitos de domínio

| Conceito | Descrição |
|---|---|
| **Usuário** | Pessoa com acesso ao sistema (advogado, secretaria ou admin) dentro do escritório. *(implementado)* |
| **Processo** | Processo judicial acompanhado pelo escritório: número CNJ, tribunal/vara, cliente, parte contrária, advogado responsável. *(planejado)* |
| **Prazo** | Compromisso com data de vencimento vinculado a um processo e a um responsável. A data é **obrigatória** e informada pelo advogado. *(planejado)* |
| **Audiência** | Evento com data-hora vinculado a um processo: tipo, local ou link, responsável. *(planejado)* |
| **Notificação** | Registro de um aviso enviado (canal, destinatário, item de origem, janela, data de envio, status). *(planejado)* |

## Integração com dados oficiais (eproc / CNJ)

O **eproc não expõe uma API REST pública e self-service** para desenvolvedores externos.
As fontes viáveis de dados oficiais são do CNJ e/ou dependem de credenciamento:

| Fonte | O que entrega | Uso no projeto | Acesso |
|---|---|---|---|
| **[API Pública do Datajud (CNJ)](https://www.cnj.jus.br/sistemas/datajud/api-publica/)** | Capa do processo + **movimentações** codificadas (padrão TPU/CNJ). Cobre os tribunais que usam eproc (TRF4, TJRS, TJSC, TJPR…). | Detectar movimentos de designação de audiência e sincronizar andamento. Não traz prazo nem audiência como campo estruturado. | Chave pública (API key) emitida pelo CNJ. Possui limite de requisições. |
| **[DJEN / Comunica API (CNJ)](https://comunica.pje.jus.br/)** — `GET https://comunicaapi.pje.jus.br/api/v1/comunicacao` | Intimações e publicações oficiais (texto + data de disponibilização e de publicação). Consulta por OAB, nome ou número de processo em uma janela de datas. | Identificar quando um prazo **começou a correr**. O cálculo da data final (dias úteis, CPC art. 224 §2º, feriados forenses) fica a cargo do sistema. | Público. |
| **eproc via MNI (SOAP)** — Modelo Nacional de Interoperabilidade | Consulta de processo, movimentos e documentos direto no eproc. | Integração opcional para escritórios credenciados. | Login/senha ou **certificado digital (A1/A3)** do advogado + convênio junto ao TRF4. |
| **[Jus.br / PDPJ](https://docs.pdpj.jus.br/) e Domicílio Judicial Eletrônico** | Comunicações processuais unificadas. | Evolução futura. | Via convênio PDPJ. |

**Decisão de produto:** no MVP, a **data do prazo é sempre informada manualmente pelo
advogado** (campo obrigatório). As integrações acima entram como automação incremental —
primeiro para *sugerir* prazos e sincronizar audiências, sem nunca substituir a
conferência humana.

## Arquitetura

```mermaid
flowchart LR
    subgraph Cliente
        Painel[Painel web / front-end]
    end
    subgraph Backend[igAdvocacia back-end - Spring Boot]
        API[API REST + JWT]
        Sched[Job agendado de verificação de datas]
        Notif[Serviço de notificações]
    end
    DB[(PostgreSQL)]
    Email[[Provedor de e-mail]]
    Wpp[[Provedor de WhatsApp]]
    subgraph Fontes oficiais - roadmap
        Datajud[(API Datajud CNJ)]
        DJEN[(DJEN / Comunica API)]
    end

    Painel --> API
    API --> DB
    Sched --> DB
    Sched --> Notif
    Notif --> Email
    Notif --> Wpp
    Sched -. futuro .-> Datajud
    Sched -. futuro .-> DJEN
```

**Componentes:**

- **API REST + JWT** — CRUD de usuários, processos, prazos e audiências; autenticação e
  autorização por perfil.
- **Job agendado** (`@Scheduled`) — varre prazos e audiências e aciona as notificações
  conforme as janelas de antecedência.
- **Serviço de notificações** — monta a mensagem, envia pelos canais habilitados e grava
  o histórico para não duplicar.
- **Ingestão de fontes oficiais** — módulo previsto para consultar Datajud e DJEN.

## Stack

- **Java 25**
- **Spring Boot 4.1** — Web, Validation, Security, Data JPA
- **PostgreSQL** (produção/dev via Docker) · **H2** (perfil de teoria/testes)
- **JWT** com [jjwt](https://github.com/jwtk/jjwt) 0.13
- **springdoc-openapi** (Swagger UI) 3.1
- **Lombok**
- Virtual threads habilitadas
- Respostas de erro padronizadas em [`ProblemDetail`](https://www.rfc-editor.org/rfc/rfc9457) (RFC 9457)
- Build: **Maven** (via `./mvnw`)

## Segurança e perfis de acesso

Autenticação **stateless** por token JWT no header `Authorization: Bearer <token>`.
O token é emitido em `POST /api/v1/auth` e validado a cada requisição por um
`OncePerRequestFilter`. Autorização por método com `@PreAuthorize`.

| Perfil | Enum | Uso pretendido |
|---|---|---|
| Administrador | `ROLE_ADMIN` | Gerencia usuários e todas as configurações do escritório. |
| Advogado | `ROLE_ADV` | Acessa seus processos, prazos e audiências. |
| Secretaria | `ROLE_SEC` | Apoio ao cadastro e acompanhamento. *(escopo de acesso ainda em definição)* |

Rotas liberadas sem autenticação: criação de conta, login e a documentação
(`/docs-igadvocacia.html`, `/openapi.yaml`, `/swagger-ui/**`).

## Status atual

**Implementado**

- Cadastro de usuário e login com emissão de JWT.
- Filtro de autorização JWT + `SecurityFilterChain` (stateless, CORS, entry point 401).
- Autorização por perfil com `@PreAuthorize` nos endpoints de usuário.
- Tratamento de erros centralizado com `ProblemDetail`.
- Configuração externalizada via `.env` + `application.yml` + `@ConfigurationProperties`.
- PostgreSQL via Docker Compose; Swagger UI.

**Ainda não implementado (roadmap)**

- Entidades e endpoints de **Processo**, **Prazo**, **Audiência**.
- **Job agendado** de verificação de datas.
- **Serviço de notificações** (e-mail e WhatsApp) e histórico de envios.
- Integração com **Datajud** e **DJEN / Comunica API**.
- Definição final do escopo de acesso do perfil `ROLE_SEC`.

## Como rodar

### Pré-requisitos

- **JDK 25**
- **Docker** e Docker Compose (para o PostgreSQL)

### 1. Configurar o ambiente

```bash
cp .env.example .env
# edite o .env e preencha POSTGRES_*, DB_* e JWT_SECRET
```

### 2. Subir o banco

```bash
docker compose up -d
```

Sobe um PostgreSQL 17 (`igadvocacia-postgres`) na porta definida em `POSTGRES_PORT`
(padrão `5433`).

### 3. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

### 4. Documentação interativa

- Swagger UI: <http://localhost:8080/docs-igadvocacia.html>
- Especificação: <http://localhost:8080/openapi.yaml>

### Exemplo rápido

```bash
# criar conta
curl -X POST http://localhost:8080/api/v1/users/create-acount \
  -H 'Content-Type: application/json' \
  -d '{"nameUser":"Fulano","sobrenomeUser":"de Tal","emailUser":"fulano@escritorio.com","passwordUser":"senha123"}'

# autenticar e obter o token
curl -X POST http://localhost:8080/api/v1/auth \
  -H 'Content-Type: application/json' \
  -d '{"emailUser":"fulano@escritorio.com","passwordUser":"senha123"}'

# usar o token
curl http://localhost:8080/api/v1/users/1 \
  -H 'Authorization: Bearer <TOKEN>'
```

## Endpoints

Base: `/api/v1`

| Método | Rota | Autenticação | Descrição |
|---|---|---|---|
| `POST` | `/users/create-acount` | pública | Cria um usuário. |
| `POST` | `/auth` | pública | Autentica e retorna o token JWT. |
| `GET` | `/users/{id}` | `ADMIN`, ou `ADV` dono do id | Consulta um usuário. |
| `PATCH` | `/users/{id}` | `ADMIN`/`ADV` dono do id | Altera a senha. |
| `GET` | `/users/all-users` | `ADMIN` | Lista todos os usuários. |

> Endpoints de processos, prazos e audiências serão adicionados conforme o roadmap.

## Variáveis de ambiente

Definidas em `.env` (não versionado). Modelo em `.env.example`.

| Variável | Usada por | Descrição |
|---|---|---|
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | docker-compose | Credenciais do container PostgreSQL. |
| `POSTGRES_PORT` | docker-compose | Porta do host mapeada para o Postgres (padrão `5433`). |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | aplicação | Conexão JDBC da aplicação com o banco. |
| `JWT_SECRET` | `JwtUtils` | Segredo de assinatura do token (string longa e aleatória). |
| `JWT_EXPIRE_DAYS` / `JWT_EXPIRE_HOURS` / `JWT_EXPIRE_MINUTES` | `JwtProperties` | Validade do token (somados). |

## Testes

```bash
./mvnw test
```

Testes de integração usam o perfil `test`. O `IT` de usuários cobre o fluxo de cadastro
e autenticação.

## Roadmap

- [x] Autenticação JWT e gestão de usuários
- [x] Autorização por perfil (`@PreAuthorize`)
- [ ] CRUD de Processo
- [ ] CRUD de Prazo (data obrigatória informada pelo advogado)
- [ ] CRUD de Audiência
- [ ] Job agendado de verificação de datas + janelas configuráveis
- [ ] Notificação por e-mail
- [ ] Notificação por WhatsApp
- [ ] Histórico de notificações (anti-duplicidade)
- [ ] Painel: endpoints de agenda e filtros
- [ ] Integração Datajud (sincronizar andamento e audiências)
- [ ] Integração DJEN / Comunica API (sugerir prazos a partir de intimações)
- [ ] Integração eproc/MNI para escritórios credenciados
