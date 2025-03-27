# ⚡ Real-Time Streaming Analytics Pipeline (Distributed Event-Driven Architecture)

> 🧩 **Enterprise-grade log analytics platform** built from scratch using  
> **Spring Boot, Kafka Streams, Redis, Elasticsearch, and React**, emulating production-scale observability systems like Netflix’s Mantis, Uber’s Marmaray, and LinkedIn’s Brooklin.

```mermaid
flowchart TD
  %% Clients → Ingestion
  subgraph Clients["Client Systems"]
    A["App A"]
    B["App B"]
  end

  subgraph Ingest["Ingestion Service<br/>(Spring Boot REST)"]
    ING
  end

  A --> ING
  B --> ING

  %% Kafka backbone
  subgraph KafkaBackbone["Kafka Topic: logs.raw"]
    K1
  end
  ING --> K1

  %% Processing
  subgraph Processor["Processor Service<br/>(Kafka Streams)"]
    PROC
  end
  K1 --> PROC

  subgraph AggTopic["Kafka Topic: logs.agg.error_rate"]
    K2
  end
  PROC --> K2

  %% Query + storage
  subgraph QueryLayer["Query Service<br/>(Elasticsearch + Redis)"]
    QRY
    ES["Elasticsearch"]
    REDIS["Redis Cache"]
  end
  K2 --> QRY
  QRY --> ES
  QRY --> REDIS

  %% Alerting
  subgraph AlertLayer["Alerting Service<br/>(Threshold Detection)"]
    ALERT
  end
  K2 --> ALERT
  ALERT --> REDIS
  ALERT --> Admin["Notification<br/>(Slack / Email)"]

  %% Gateway + UI
  subgraph GatewayLayer["Gateway Service<br/>(API Gateway + Rate Limiter)"]
    GATE
  end
  QRY --> GATE
  GATE --> UI["React Dashboard<br/>(Live Search + Metrics)"]

  %% Monitoring
  subgraph Monitoring["Prometheus / Grafana / Zipkin"]
    PROM["Prometheus"]
    GRAF["Grafana"]
    ZIP["Zipkin"]
  end
  PROC --> PROM
  ING --> ZIP
  QRY --> ZIP
  GATE --> ZIP
  PROM --> GRAF

  classDef box fill:#282c34,stroke:#61dafb,color:#fff,stroke-width:1px;
  class ING,PROC,QRY,GATE,ALERT,ES,REDIS,PROM,GRAF,UI,ZIP box;
```


  # Project Structure

  rtsa-pipeline/
  
├── build.gradle.kts

├── settings.gradle.kts

├── docker-compose.yml

├── common/                   # Shared Avro schemas

├── ingestion-service/         # Kafka Producer microservice

├── processor-service/         # Kafka Streams aggregator

├── query-service/             # Search + SSE metrics (Redis cache)

├── gateway-service/           # API Gateway + Redis rate limiter

├── alerting-service/          # Alert threshold detector

├── dashboard-frontend/        # React + Ant Design dashboard

├── infra/                     # Prometheus config, Grafana dashboards

└── docs/                      # Architecture & screenshots


# Core Competencies — The Talent Section
 ## Distributed Systems & Architecture

Designed with Kafka as the central event backbone (partitioned by app|region, replicated for fault tolerance)

Implemented Kafka Streams windowed aggregations for real-time log analytics (1-minute tumbling windows)

Used Avro Schemas + Apicurio Registry for schema evolution and strong data contracts

Applied CAP theorem reasoning — Cassandra/AP design for durability, Elasticsearch/CP for query consistency

## Backend Engineering (Spring Boot)

Multi-module Gradle build, each service fully isolated with its own dependencies

Ingestion Service: Async Kafka producer, backpressure-safe REST API

Processor Service: Stateless vs. stateful Kafka Streams topology with window stores

Query Service: Combines Elasticsearch search + Redis cache + SSE for streaming metrics

Gateway Service: Central API gateway using Spring Cloud Gateway, Redis-based rate limiter, and CORS handling

Alerting Service: Kafka consumer with Redis deduplication; triggers Slack/email alerts
## DevOps & Observability

All services containerized with individual Dockerfiles and orchestrated using Docker Compose

Prometheus scrapes /actuator/prometheus metrics; Grafana visualizes system health

Zipkin tracing for end-to-end span visibility across microservices

Liveness/readiness probes (in K8s manifests, optional Helm chart) for self-healing deployment

JVM tuning (-Xms, -Xmx, GC logging) and Micrometer integration

## Data & Storage Strategy

Redis serves dual roles: query cache (low-latency) and rate limiter (high-speed atomic ops)

Elasticsearch indexes structured logs for full-text search and time-based queries

Cassandra (future phase) for high-throughput append-only storage and replication

Demonstrates understanding of eventual consistency and read/write trade-offs

## Frontend Engineering

Built using React 18 + Vite + Ant Design

Real-time data updates via Server-Sent Events (SSE)

Dynamic error-rate dashboard, live log search, and query latency charts

Seamless integration through Gateway proxy (CORS + load balancing ready)

## Scalability & Reliability

Fault-tolerant design: each service independently restartable

Horizontal scalability via Kafka partitions and Kubernetes replicas

Redis and Kafka replication for high availability

Backpressure control through Kafka consumer groups and producer batching

## Tooling & Automation

Gradle multi-module build automation (root + per-service dependencies)

Helm chart (optional) for k8s deployment templating

CI/CD ready: easily extendable with GitHub Actions for build and test

IaC mindset: consistent environment setup via bootstrap.sh + extend_full_stack.sh

