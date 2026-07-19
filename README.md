# SignalScore

[![CI](https://github.com/ABHIJEET-MUNESHWAR/SignalScore/actions/workflows/ci.yml/badge.svg)](https://github.com/ABHIJEET-MUNESHWAR/SignalScore/actions/workflows/ci.yml)
[![Stars](https://img.shields.io/github/stars/ABHIJEET-MUNESHWAR/SignalScore?style=flat)](https://github.com/ABHIJEET-MUNESHWAR/SignalScore/stargazers)
[![Issues](https://img.shields.io/github/issues/ABHIJEET-MUNESHWAR/SignalScore)](https://github.com/ABHIJEET-MUNESHWAR/SignalScore/issues)
[![Last Commit](https://img.shields.io/github/last-commit/ABHIJEET-MUNESHWAR/SignalScore)](https://github.com/ABHIJEET-MUNESHWAR/SignalScore/commits)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/projects/jdk/25/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-green.svg)](https://spring.io/projects/spring-boot)

> A **real-time financial-signals credit decision engine** — the "look beyond the credit
> score" brain behind LoanForge. SignalScore consumes bank-linking/transaction signal events
> from Kafka, maintains rolling per-customer feature vectors, and serves bounded, risk-priced
> credit offers over REST with a GenAI-generated rationale.

## Table of Contents

1. [Why SignalScore](#why-signalscore)
2. [Architecture](#architecture)
3. [Components](#components)
4. [Decision Flow](#decision-flow)
5. [Tech & Patterns](#tech--patterns)
6. [API](#api)
7. [Getting Started](#getting-started)
8. [Testing & Coverage](#testing--coverage)
9. [Performance & Complexity](#performance--complexity)
10. [Observability](#observability)
11. [Project Structure](#project-structure)
12. [Self-Evaluation](#self-evaluation)

## Why SignalScore

Tilt/NIRA's differentiator is deciding on **real-time financial signals**, not a bureau score.
SignalScore is that engine: an online feature-engineering pipeline (`Signal → FeatureVector`)
plus a pluggable decision policy (`FeatureVector → CreditOffer`). It's stateless-per-request
over a lock-free feature store, so it scales horizontally and decides in sub-millisecond time.

## Architecture

```mermaid
flowchart LR
    Feeds["Bank-link / txn feeds"] -->|signals.raw| K["Kafka"]
    K --> C["SignalKafkaConsumer<br/>(batch, parallel)"]
    C --> AGG["FeatureAggregationService<br/>(parallel fold by customer)"]
    AGG --> FS["FeatureStore<br/>(lock-free, sharded by customerId)"]
    LF["LoanForge"] -->|POST /decisions| API["DecisionController"]
    API --> DS["DecisionService"]
    DS --> FS
    DS --> POL["DecisionPolicy (Strategy)"]
    DS --> LLM["LlmRationaleAdapter (GenAI, CB+timeout)"]
    DS --> OBS["Micrometer → Prometheus"]
```

## Components

| Component | Layer | Responsibility |
|---|---|---|
| `Signal` | domain | Immutable financial signal event |
| `FeatureVector` | domain | Rolling features + derived ratios (stability, reliability) |
| `FeatureFolder` | domain | Pure fold of a signal into features (parallelisable) |
| `DecisionPolicy` / `WeightedDecisionPolicy` | domain | Strategy: features → risk score → bounded offer |
| `CreditOffer` | domain | Approve/decline verdict + band + price |
| `DecisionService` | application | Read features → apply policy → GenAI rationale |
| `FeatureAggregationService` | application | Batch/parallel ingest by customer partition |
| `FeatureStore` / `InMemoryFeatureStore` | port/infra | Lock-free CAS store, shardable by customer |
| `DecisionController` | infra | REST decision API (rate-limited) |
| `SignalKafkaConsumer` | infra | Batch consumer of the raw signal stream |
| `LlmRationaleAdapter` | infra | GenAI explanation with resilient fallback |

## Decision Flow

```mermaid
sequenceDiagram
    participant L as LoanForge
    participant A as DecisionController
    participant S as DecisionService
    participant F as FeatureStore
    participant P as DecisionPolicy
    participant G as LLM (GenAI)
    L->>A: POST /api/v1/decisions
    A->>S: decide(customer, amount)
    S->>F: getOrEmpty(customer)
    F-->>S: FeatureVector
    S->>P: decide(features, amount)
    P-->>S: CreditOffer (band, limit, rate)
    S->>G: explain(features, offer)  [timeout/CB → template fallback]
    G-->>S: rationale
    S-->>A: enriched CreditOffer
    A-->>L: DecisionResponse
```

## Tech & Patterns

- **Architecture:** Hexagonal; streaming (event-driven) ingest + synchronous decision read.
- **Design patterns:** Strategy (`DecisionPolicy`), Adapter (store/LLM), Template-method
  (resilience wrappers), functional Fold (`FeatureFolder`), Value Object (`FeatureVector`).
- **Concurrency:** lock-free `ConcurrentHashMap.compute` store; parallel batch fold grouped
  by shard key; concurrent Kafka listener across partitions.
- **Resilience:** rate limiter on the decision API; timeout + circuit breaker on the LLM.
- **GenAI:** `LlmRationaleAdapter` produces applicant-friendly explanations; disabled/failed
  model degrades to a deterministic template.
- **Type-safety:** enums for signal types & risk bands; immutable records throughout.

## API

REST (fewer than 5 machine-to-machine endpoints, so REST over GraphQL):

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/v1/decisions` | Score a credit request |
| POST | `/api/v1/customers/{id}/signals` | Ingest a single signal |
| GET  | `/api/v1/customers/{id}/features` | Inspect a customer's live features |

See `postman_collection.json`.

## Getting Started

```bash
docker compose up --build          # Kafka + Prometheus + Grafana + service
# or
mvn spring-boot:run                # http://localhost:8081
```

## Testing & Coverage

```bash
mvn clean verify                   # unit + web-slice tests + JaCoCo 90% gate
```

| Suite | Focus |
|---|---|
| `FeatureFolderTest` | signal folding, income/spend/reliability accumulation |
| `WeightedDecisionPolicyTest` | approve/decline, banding, bounded limits, edge cases |
| `DecisionServiceTest` | rationale enrichment + policy integration |
| `DecisionControllerTest` | REST slice: 200 approve, 400 validation |

> Expected: `Tests run: 12, Failures: 0, Errors: 0`. _(Fill in real `mvn verify` output.)_

## Performance & Complexity

| Operation | Complexity | Notes |
|---|---|---|
| Signal fold | O(1) | pure, allocation-light |
| Batch ingest | O(n/p) | n signals over p cores, grouped by customer |
| Decision | O(1) | single map read + constant-time policy |
| Feature read | O(1) | hash lookup |

## Observability

Micrometer → Prometheus (`/actuator/prometheus`), `@Timed` decisions, band-tagged counters,
OTLP tracing, structured logs with trace/span ids. Dashboards & alerts in `monitoring/`.

## Project Structure

```
src/main/java/com/abhijeet/signalscore
├── domain/            # Signal, FeatureVector, FeatureFolder, DecisionPolicy, CreditOffer
├── application/       # ports + DecisionService + FeatureAggregationService
└── infrastructure/    # rest, messaging, store, ai, config
```

## Self-Evaluation

See [EVALUATION.md](EVALUATION.md).
