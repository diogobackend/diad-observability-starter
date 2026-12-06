# DIAD Observability Starter

Documentação/repositório principal → https://github.com/diogobackend/diad-simulation-platform

Biblioteca de observabilidade compartilhada da plataforma
**Dia D Simulation Platform (DIAD)**, responsável por centralizar
e padronizar a instrumentação dos microsserviços.

O projeto fornece uma infraestrutura reutilizável para logging
estruturado, rastreamento distribuído, métricas, identificação
de requisições e proteção de informações sensíveis.

Desenvolvido como um Spring Boot Starter customizado, permite
a integração com aplicações Java e Kotlin por meio de uma
dependência Gradle ou Maven, sem necessidade de duplicação
de configurações.

---

## Sumário

- [Objetivo](#objetivo)
- [Responsabilidades](#responsabilidades)
- [Stack tecnológica](#stack-tecnológica)
- [Arquitetura](#arquitetura)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Logging estruturado](#logging-estruturado)
- [Correlation ID](#correlation-id)
- [Distributed Tracing](#distributed-tracing)
- [Métricas](#métricas)
- [Mascaramento de dados sensíveis](#mascaramento-de-dados-sensíveis)
- [Integração com microsserviços](#integração-com-microsserviços)
- [Configuração](#configuração)
- [Build](#build)
- [Publicação da biblioteca](#publicação-da-biblioteca)
- [Testes](#testes)
- [Cobertura de código](#cobertura-de-código)
- [Padronização de código](#padronização-de-código)
- [Decisões arquiteturais](#decisões-arquiteturais)
- [Roadmap](#roadmap)
- [Microsserviços consumidores](#microsserviços-consumidores)
- [Autor](#autor)

---

## Objetivo

Centralizar os recursos de observabilidade da plataforma DIAD,
garantindo consistência, rastreabilidade e padronização entre
todos os microsserviços.

A biblioteca busca:

- Evitar duplicação de código de infraestrutura.
- Padronizar os logs das aplicações.
- Facilitar a investigação de incidentes.
- Permitir o rastreamento de requisições distribuídas.
- Monitorar disponibilidade e desempenho.
- Proteger informações sensíveis.
- Simplificar a integração com ferramentas de observabilidade.

---

## Responsabilidades

O DIAD Observability Starter foi projetado para fornecer:

- Logging estruturado em JSON.
- Configuração automática via Spring Boot.
- Identificação do microsserviço de origem.
- Geração e propagação de Correlation ID.
- Propagação de Trace ID e Span ID.
- Instrumentação de requisições HTTP.
- Monitoramento do tempo de execução.
- Padronização dos logs de exceções.
- Integração com OpenTelemetry.
- Integração com Micrometer.
- Exposição de métricas para Prometheus.
- Mascaramento de informações sensíveis.
- Suporte à observabilidade distribuída.
- Propagação de contexto em operações assíncronas.

---

## Stack tecnológica

| Tecnologia | Finalidade |
|------------|------------|
| Java 25 | Linguagem de desenvolvimento |
| Spring Boot 4 | Configuração automática |
| Gradle | Build e gerenciamento de dependências |
| SLF4J | Abstração de logging |
| Logback | Implementação de logging |
| OpenTelemetry | Telemetria e tracing distribuído |
| Micrometer | Instrumentação de métricas |
| Prometheus | Coleta de métricas |
| JUnit 5 | Testes unitários |
| Mockito | Simulação de dependências |
| JaCoCo | Cobertura de código |
| Checkstyle | Padronização de código Java |
| Maven Publish | Publicação da biblioteca |
| GitHub Packages | Distribuição planejada do artefato |

---

## Arquitetura

O projeto utiliza uma arquitetura modular organizada por
responsabilidades técnicas.

Por se tratar de uma biblioteca de infraestrutura, não utiliza
arquitetura hexagonal, Ports, Adapters ou Use Cases.

A organização prioriza:

- SOLID.
- Clean Code.
- Responsabilidade única.
- Baixo acoplamento.
- Alta coesão.
- Reutilização de componentes.
- Configuração automática.
- Facilidade de manutenção e testes.

### Visão geral

```mermaid
flowchart TD
    AUTH[Auth Service]
    CANDIDATE[Candidate Service]
    EXAM[Exam Service]
    OTHER[Other Microservices]

    AUTH --> STARTER
    CANDIDATE --> STARTER
    EXAM --> STARTER
    OTHER --> STARTER

    subgraph STARTER[DIAD Observability Starter]
        LOGGING[Structured Logging]
        CORRELATION[Correlation ID]
        TRACING[Distributed Tracing]
        METRICS[Metrics]
        MASKING[Data Masking]
    end

    LOGGING --> LOGBACK[Logback]
    TRACING --> OTEL[OpenTelemetry Collector]
    METRICS --> PROMETHEUS[Prometheus]

    PROMETHEUS --> GRAFANA[Grafana]
    OTEL --> BACKEND[Tracing Backend]
```

O Starter é incorporado ao processo de cada microsserviço.

Não possui servidor próprio, banco de dados ou execução
independente.

---

## Estrutura do projeto

Estrutura planejada:

```text
diad-observability-starter/
├── config/
│   └── checkstyle/
│       └── checkstyle.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── diadsimulation/
│   │   │           └── observability/
│   │   │               ├── configuration/
│   │   │               ├── properties/
│   │   │               ├── logging/
│   │   │               ├── filter/
│   │   │               ├── tracing/
│   │   │               ├── metrics/
│   │   │               ├── masking/
│   │   │               └── constants/
│   │   └── resources/
│   │       └── META-INF/
│   │           └── spring/
│   │               └── AutoConfiguration.imports
│   └── test/
│       └── java/
│           └── com/
│               └── diadsimulation/
│                   └── observability/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── .gitignore
└── README.md
```

### Responsabilidades dos pacotes

| Pacote | Responsabilidade |
|--------|------------------|
| configuration | Configuração automática dos componentes |
| properties | Propriedades configuráveis da biblioteca |
| logging | Padronização e processamento dos logs |
| filter | Interceptação e instrumentação HTTP |
| tracing | Rastreamento distribuído |
| metrics | Instrumentação e registro de métricas |
| masking | Proteção de informações sensíveis |
| constants | Constantes compartilhadas |

---

## Logging estruturado

A biblioteca deverá disponibilizar logs estruturados em JSON,
facilitando a indexação, consulta e análise centralizada.

### Exemplo de log

```json
{
  "timestamp": "2026-12-05T20:00:00Z",
  "level": "INFO",
  "service": "diad-auth-service",
  "environment": "development",
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "spanId": "00f067aa0ba902b7",
  "logger": "AuthController",
  "message": "User authenticated successfully",
  "httpMethod": "POST",
  "httpPath": "/login",
  "httpStatus": 200,
  "durationMs": 125
}
```

### Níveis de logging

| Nível | Utilização |
|-------|------------|
| TRACE | Rastreamento detalhado |
| DEBUG | Informações de diagnóstico |
| INFO | Eventos relevantes da aplicação |
| WARN | Comportamentos inesperados não críticos |
| ERROR | Falhas durante o processamento |

Os logs não deverão registrar credenciais, tokens ou dados
pessoais sensíveis em texto puro.

---

## Correlation ID

O Correlation ID será utilizado para identificar uma operação
ao longo dos diferentes microsserviços envolvidos.

### Fluxo

```mermaid
sequenceDiagram
    participant Client
    participant Gateway
    participant Auth
    participant Candidate

    Client->>Gateway: HTTP Request
    Note over Gateway: Generate or validate Correlation ID
    Gateway->>Auth: Request + Correlation ID
    Auth-->>Gateway: Response
    Gateway->>Candidate: Request + Correlation ID
    Candidate-->>Gateway: Response
    Gateway-->>Client: Response + Correlation ID
```

Header padronizado:

```http
X-Correlation-ID: 550e8400-e29b-41d4-a716-446655440000
```

### Comportamento esperado

- Gerar um identificador quando não existir.
- Validar identificadores recebidos.
- Disponibilizar o identificador no contexto de logging.
- Propagar o identificador entre serviços instrumentados.
- Retornar o identificador no header da resposta.
- Remover o contexto ao finalizar o processamento.

---

## Distributed Tracing

O tracing distribuído será implementado utilizando OpenTelemetry
e a infraestrutura de observabilidade do Spring Boot.

Permitirá acompanhar uma operação através dos microsserviços
envolvidos, identificando:

- Trace ID.
- Span ID.
- Serviço de origem.
- Serviço de destino.
- Tempo de execução.
- Falhas de comunicação.
- Dependências externas.
- Gargalos de desempenho.

A propagação de contexto deverá seguir o padrão W3C Trace Context.

```http
traceparent: 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01
```

A infraestrutura de coleta e armazenamento será mantida
separadamente no repositório `diad-platform-infra`.

---

## Métricas

A instrumentação de métricas utilizará Micrometer e Prometheus.

### Métricas previstas

- Quantidade de requisições HTTP.
- Tempo de resposta.
- Taxa de erros.
- Disponibilidade das aplicações.
- Utilização de memória.
- Utilização de CPU.
- Threads da JVM.
- Garbage Collection.
- Métricas de mensageria, quando aplicável.
- Métricas de integrações externas.
- Métricas customizadas dos microsserviços.

### Endpoints de monitoramento

Quando habilitados na aplicação consumidora:

| Endpoint | Responsabilidade |
|----------|------------------|
| `/actuator/health` | Estado de saúde da aplicação |
| `/actuator/metrics` | Consulta de métricas |
| `/actuator/prometheus` | Exportação para Prometheus |

A exposição e a proteção dos endpoints deverão ser configuradas
pelos microsserviços consumidores.

---

## Mascaramento de dados sensíveis

A biblioteca deverá proteger informações sensíveis durante
o processamento e a geração dos logs.

### Informações protegidas

- Senhas.
- CPF.
- RG.
- Access tokens.
- Refresh tokens.
- Authorization headers.
- Cookies de autenticação.
- API Keys.
- Secrets.
- Credenciais de banco de dados.

### Exemplo

```json
{
  "email": "candidate@diadsimulation.com",
  "password": "[REDACTED]",
  "cpf": "[REDACTED]",
  "accessToken": "[REDACTED]",
  "refreshToken": "[REDACTED]"
}
```

O mascaramento deverá ocorrer antes da emissão dos logs.

Corpos de requisições e respostas não deverão ser registrados
automaticamente sem uma política explícita de segurança.

---

## Integração com microsserviços

O Starter será distribuído como uma biblioteca JAR.

As aplicações consumidoras não precisarão executar uma instância
independente do Starter.

### Dependência Gradle

```kotlin
dependencies {
    implementation(
        "com.diadsimulation:diad-observability-starter:0.0.1-SNAPSHOT"
    )
}
```

### Dependência Maven

```xml
<dependency>
    <groupId>com.diadsimulation</groupId>
    <artifactId>diad-observability-starter</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

A configuração automática será disponibilizada por meio do arquivo:

```text
META-INF/spring/AutoConfiguration.imports
```

Após a implementação da configuração automática, os componentes
serão carregados durante a inicialização do microsserviço consumidor.

---

## Configuração

A biblioteca deverá permitir a configuração individual de seus
recursos por meio do `application.yml` da aplicação consumidora.

### Exemplo de configuração planejada

```yaml
spring:
  application:
    name: diad-auth-service

diad:
  observability:
    enabled: true

    logging:
      enabled: true
      structured: true

    correlation:
      enabled: true
      header-name: X-Correlation-ID

    tracing:
      enabled: true

    metrics:
      enabled: true

    masking:
      enabled: true

management:
  endpoints:
    web:
      exposure:
        include:
          - health
          - prometheus

  tracing:
    sampling:
      probability: 1.0
```

As propriedades customizadas serão implementadas durante
o desenvolvimento da biblioteca.

Os parâmetros de exportação, amostragem e exposição de métricas
deverão ser ajustados de acordo com cada ambiente.

---

## Build

### Pré-requisitos

- Java 25.
- Git.
- Gradle Wrapper.
- Acesso ao Maven Central.

### Clonar o repositório

```bash
git clone https://github.com/diogobackend/diad-observability-starter.git
```

```bash
cd diad-observability-starter
```

### Compilar a biblioteca

Windows:

```powershell
.\gradlew.bat clean assemble
```

Linux ou macOS:

```bash
./gradlew clean assemble
```

### Executar o build completo

Windows:

```powershell
.\gradlew.bat clean build
```

Linux ou macOS:

```bash
./gradlew clean build
```

O build completo executará as verificações configuradas,
incluindo testes e Checkstyle.

A configuração do Checkstyle deverá estar disponível antes
da execução do build completo.

### Artefato gerado

```text
build/libs/diad-observability-starter-0.0.1-SNAPSHOT.jar
```

Também serão disponibilizados os artefatos de código-fonte
e documentação Java.

---

## Publicação da biblioteca

### Maven Local

Para disponibilizar a biblioteca localmente:

Windows:

```powershell
.\gradlew.bat publishToMavenLocal
```

Linux ou macOS:

```bash
./gradlew publishToMavenLocal
```

No microsserviço consumidor:

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}
```

Adicionar a dependência:

```kotlin
dependencies {
    implementation(
        "com.diadsimulation:diad-observability-starter:0.0.1-SNAPSHOT"
    )
}
```

### GitHub Packages

A publicação remota da biblioteca será realizada futuramente
por meio do GitHub Packages.

O processo deverá contemplar:

- Versionamento dos artefatos.
- Publicação automatizada.
- Autenticação segura.
- Controle de acesso.
- Integração com GitHub Actions.
- Distribuição para os microsserviços consumidores.

Credenciais de publicação não deverão ser armazenadas
diretamente no código-fonte.

---

## Testes

Os testes serão desenvolvidos utilizando JUnit 5 e Mockito.

### Estratégia

- Testes unitários.
- Testes parametrizados.
- Testes de configuração automática.
- Testes de integração.
- Testes de propagação de contexto.
- Testes de mascaramento de dados.
- Testes de instrumentação HTTP.
- Testes de métricas.
- Testes de tracing.

### Executar testes

Windows:

```powershell
.\gradlew.bat test
```

Linux ou macOS:

```bash
./gradlew test
```

### Boas práticas

- Utilizar nomes descritivos.
- Isolar dados de teste.
- Evitar strings espalhadas nos métodos.
- Utilizar builders externos quando necessário.
- Evitar builders intermediários desnecessários.
- Testar cenários positivos e negativos.
- Utilizar mocks somente quando necessário.
- Garantir testes independentes e determinísticos.

---

## Cobertura de código

A cobertura de testes será monitorada utilizando JaCoCo.

A meta estabelecida para o projeto é de 100% de cobertura
de instruções nas classes consideradas elegíveis.

### Gerar relatório HTML

Windows:

```powershell
.\gradlew.bat test jacocoTestReport
```

Linux ou macOS:

```bash
./gradlew test jacocoTestReport
```

### Relatório

```text
build/reports/jacoco/test/html/index.html
```

### Verificar cobertura mínima

Windows:

```powershell
.\gradlew.bat jacocoTestCoverageVerification
```

Linux ou macOS:

```bash
./gradlew jacocoTestCoverageVerification
```

A cobertura será acompanhada continuamente durante
o desenvolvimento da biblioteca.

---

## Padronização de código

O projeto utilizará Checkstyle para garantir consistência
na escrita do código Java.

### Arquivo de configuração

```text
config/checkstyle/checkstyle.xml
```

### Verificar código de produção

```powershell
.\gradlew.bat checkstyleMain
```

### Verificar código de testes

```powershell
.\gradlew.bat checkstyleTest
```

### Verificar todo o projeto

```powershell
.\gradlew.bat check
```

A configuração deverá garantir:

- Padronização de nomes.
- Organização de imports.
- Identação consistente.
- Organização das classes.
- Legibilidade.
- Ausência de imports desnecessários.
- Respeito às convenções Java.

O Checkstyle realiza verificações de estilo, não formatação
automática do código.

---

## Decisões arquiteturais

| Característica | Decisão |
|----------------|---------|
| Tipo de projeto | Spring Boot Starter |
| Linguagem | Java 25 |
| Spring Boot | 4.x |
| Arquitetura | Modular por responsabilidade técnica |
| Build | Gradle Kotlin DSL |
| Distribuição | Biblioteca JAR |
| Execução independente | Não |
| Servidor próprio | Não |
| Banco de dados próprio | Não |
| Dockerfile próprio | Não |
| Configuração automática | Sim |
| Compatibilidade com Java | Sim, Java 25 ou compatível |
| Compatibilidade com Kotlin | Sim, em JVM compatível |
| Publicação local | Maven Local |
| Publicação remota | GitHub Packages |
| Cobertura pretendida | 100% |

### Por que não utilizar arquitetura hexagonal?

A biblioteca não possui regras de negócio ou domínio próprio.

Uma arquitetura organizada por responsabilidades técnicas
é suficiente para atender aos requisitos de modularidade,
manutenção, reutilização e testabilidade.

### Por que não utilizar Docker?

A biblioteca não possui execução independente.

Seu código será incorporado ao processo dos microsserviços
consumidores por meio de uma dependência JAR.

Os componentes externos de observabilidade serão executados
na infraestrutura da plataforma.

---

## Roadmap

### Etapa 1 — Estrutura inicial

- [x] Criação do projeto.
- [x] Configuração do Java 25.
- [x] Configuração do Gradle.
- [x] Configuração do Spring Boot BOM.
- [x] Configuração das dependências.
- [x] Configuração inicial do JaCoCo.
- [x] Configuração do Maven Publish.
- [x] Documentação inicial.
- [ ] Configuração das regras do Checkstyle.
- [ ] Remoção da aplicação executável gerada pelo Initializr.

### Etapa 2 — Configuração automática

- [ ] ObservabilityProperties.
- [ ] ObservabilityAutoConfiguration.
- [ ] Registro em AutoConfiguration.imports.
- [ ] Configuração condicional dos componentes.
- [ ] Testes de configuração automática.

### Etapa 3 — Logging

- [ ] Logging estruturado em JSON.
- [ ] Padronização dos campos.
- [ ] Identificação do microsserviço.
- [ ] Configuração do MDC.
- [ ] Padronização dos logs de exceções.
- [ ] Testes unitários.

### Etapa 4 — Correlation ID

- [ ] Geração de Correlation ID.
- [ ] Validação do identificador recebido.
- [ ] Filtro de requisições HTTP.
- [ ] Propagação do identificador.
- [ ] Limpeza do contexto.
- [ ] Testes unitários.

### Etapa 5 — Segurança dos logs

- [ ] Mascaramento de CPF.
- [ ] Mascaramento de RG.
- [ ] Proteção de senhas.
- [ ] Proteção de access tokens.
- [ ] Proteção de refresh tokens.
- [ ] Proteção de headers sensíveis.
- [ ] Testes unitários.

### Etapa 6 — Distributed Tracing

- [ ] Integração com OpenTelemetry.
- [ ] Propagação de Trace ID.
- [ ] Propagação de Span ID.
- [ ] Instrumentação HTTP.
- [ ] Instrumentação de chamadas externas.
- [ ] Propagação de contexto assíncrono.
- [ ] Testes unitários.

### Etapa 7 — Métricas

- [ ] Integração com Micrometer.
- [ ] Integração com Prometheus.
- [ ] Monitoramento de requisições.
- [ ] Monitoramento de latência.
- [ ] Monitoramento de erros.
- [ ] Suporte a métricas customizadas.
- [ ] Testes unitários.

### Etapa 8 — Integração com Auth Service

- [ ] Publicação no Maven Local.
- [ ] Adição da dependência no Auth Service.
- [ ] Validação da configuração automática.
- [ ] Validação dos logs estruturados.
- [ ] Validação do Correlation ID.
- [ ] Validação do tracing.
- [ ] Validação das métricas.
- [ ] Validação do mascaramento.
- [ ] Testes de integração.

### Etapa 9 — Distribuição

- [ ] Configuração do GitHub Packages.
- [ ] Configuração do GitHub Actions.
- [ ] Automação do build.
- [ ] Automação dos testes.
- [ ] Verificação de cobertura.
- [ ] Publicação da primeira versão estável.

---

## Microsserviços consumidores

A biblioteca será utilizada pelos seguintes componentes
da plataforma DIAD:

| Microsserviço | Integração |
|---------------|------------|
| diad-auth-service | Planejada |
| diad-api-gateway | Planejada |
| diad-config-server | Planejada |
| diad-candidate-service | Planejada |
| diad-exam-service | Planejada |
| diad-question-service | Planejada |
| diad-application-service | Planejada |
| diad-answer-service | Planejada |
| diad-security-service | Planejada |
| diad-scoring-service | Planejada |
| diad-performance-service | Planejada |
| diad-ranking-service | Planejada |
| diad-orchestrator-service | Planejada |
| diad-communication-service | Planejada |

A integração com cada componente deverá respeitar seu modelo
de execução, incluindo aplicações Servlet, reativas e assíncronas.

A infraestrutura externa de observabilidade será mantida
no repositório `diad-platform-infra`.

---

## Autor

**Diogo dos Santos Ferreira**

Software Engineer | Backend Developer

- Java
- Kotlin
- Spring Boot
- Microservices
- Distributed Systems
- Software Architecture
- Observability

GitHub: [diogobackend](https://github.com/diogobackend)

---

**Dia D Simulation Platform — DIAD**

Centralized Observability for Distributed Systems.
