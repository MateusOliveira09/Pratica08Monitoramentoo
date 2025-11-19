# Prática 08: Monitoramento Completo com Spring Boot, Prometheus e Grafana

Este projeto é uma simulação da implementação de um sistema de monitoramento completo para uma aplicação Spring Boot, utilizando as ferramentas Prometheus e Grafana, conforme a Prática 08.

## 1. Visão Geral do Projeto

O projeto simula o **PedidoService**, uma API REST responsável por processar pedidos em um e-commerce. O monitoramento é implementado para coletar:

*   **Métricas Técnicas:** Uso de CPU, tempo de resposta, taxa de requisições, erros HTTP (via Spring Boot Actuator e Micrometer).
*   **Métricas de Negócio:** Quantidade de pedidos criados por minuto e valor médio dos pedidos (via Micrometer customizado).

## 2. Estrutura de Pastas

A estrutura de pastas está organizada da seguinte forma:

```
Prática 08 - Monitoramento/
├── docker/
│   ├── docker-compose.yml          # Orquestração de Prometheus e Grafana
│   └── prometheus.yml              # Configuração de scrape do Prometheus
├── pom.xml                         # Dependências de monitoramento (Actuator, Micrometer)
├── README.md                       # Este arquivo
└── src/main/
    ├── resources/
    │   └── application.yml         # Configuração do Actuator
    └── java/com/exemplo/pedidoservice/
        ├── PedidoServiceApplication.java # Classe principal da aplicação
        ├── controller/
        │   └── PedidoController.java     # Controller REST com endpoints
        └── service/
            └── PedidoService.java        # Serviço com métrica de negócio customizada
```

## 3. Configuração da Infraestrutura

### 3.1. Docker Compose (`docker/docker-compose.yml`)

O arquivo `docker-compose.yml` define os serviços de monitoramento:

| Serviço | Imagem | Porta | Função |
| :--- | :--- | :--- | :--- |
| `prometheus` | `prom/prometheus` | `9090` | Coleta e armazenamento de métricas. |
| `grafana` | `grafana/grafana` | `3000` | Visualização de métricas e dashboards. |

### 3.2. Prometheus (`docker/prometheus.yml`)

Configurado para buscar métricas do `pedido-service` no endpoint `/actuator/prometheus` a cada 5 segundos.

```yaml
scrape_configs:
  - job_name: 'pedido-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['host.docker.internal:8080'] # Endereço da aplicação Spring Boot
```

## 4. Configuração da Aplicação Spring Boot

### 4.1. Dependências (`pom.xml`)

As dependências essenciais para o monitoramento são:

*   `spring-boot-starter-actuator`: Habilita os endpoints de monitoramento.
*   `micrometer-registry-prometheus`: Exporta as métricas no formato compatível com o Prometheus.

### 4.2. Configuração do Actuator (`src/main/resources/application.yml`)

O Actuator é configurado para expor os endpoints necessários:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, prometheus, metrics
```

### 4.3. Arquivos da API

*   **`PedidoServiceApplication.java`**: Classe principal para inicializar a aplicação Spring Boot.
*   **`PedidoController.java`**: Define o endpoint `/pedidos` para criação de pedidos e um endpoint `/status`. Inclui lógica para simular a chamada ao serviço e erros 500 ocasionais.
*   **`PedidoService.java`**: Contém a lógica de negócio simulada e a implementação da métrica de negócio customizada (`pedidos.valor`) usando o Micrometer.

## 5. Como Executar o Projeto

Para executar o projeto e visualizar o monitoramento, siga os passos:

1.  **Pré-requisitos:** Instale o Docker e o Docker Compose.
2.  **Aplicação Spring Boot:** O `pedido-service` deve ser compilado e executado na porta `8080`.
3.  **Infraestrutura de Monitoramento:** Na pasta `docker`, execute:
    ```bash
    docker compose up -d
    ```
4.  **Acessar Grafana:** Abra o navegador em `http://localhost:3000` (Login/Senha: `admin`/`admin`).
5.  **Configurar Fonte de Dados:** Adicione o Prometheus como fonte de dados, utilizando a URL `http://prometheus:9090`.
6.  **Visualizar:** Importe um dashboard (ex: ID 4701 ou 6756) para visualizar as métricas.

## 6. Alertas (Exemplo)

Um exemplo de regra de alerta para alta taxa de erros 5xx, a ser configurada no Prometheus:

```yaml
- alert: HighErrorRate
  expr: rate(http_server_errors_total[1m]) > 5
  for: 1m
  labels:
    severity: critical
  annotations:
    summary: "Taxa de erro HTTP alta"
    description: "Mais de 5 erros 5xx por minuto detectados no PedidoService."
```
