# SignalScore — Self-Evaluation

| # | Guideline | Status | Evidence |
|---|---|---|---|
| 1 | SOLID | ✅ | Strategy policy (OCP), ports (DIP), SRP per class |
| 2 | Microservice pattern | ✅ | Event-driven streaming ingest + CQRS read model |
| 3 | Design patterns | ✅ | Strategy, Adapter, Template-method, Fold, Value Object |
| 4 | Partitioning / sharding | ✅ | Feature store keyed & shardable by customerId; batch grouped by shard |
| 5 | Timeouts / retry / fault tolerance | ✅ | LLM timeout + CB; template fallback |
| 6 | Rate limit / circuit breaker | ✅ | RateLimiter on decision API; CB on LLM |
| 7 | Error handling | ✅ | ProblemDetail advice; graceful GenAI degradation |
| 8 | GraphQL vs REST | ✅ | REST correct (small M2M surface, <5 endpoints) |
| 9 | Coverage | 🟡 | Unit + web slice; JaCoCo 90% gate; Kafka IT backlog |
| 10 | Modular/reusable | ✅ | Pure domain, swappable adapters |
| 11 | GenAI / Agentic | ✅ | LLM rationale adapter; agentic explainer is drop-in |
| 12 | Generics | ✅ | `UnaryOperator<FeatureVector>` store API, generic Kafka types |
| 13 | Type-safety | ✅ | Enums, immutable records, self-validating VOs |
| 14 | README + diagrams + badges | ✅ | TOC, mermaid, badges, complexity table |
| 15 | Observability | ✅ | Micrometer + OTLP + band metrics |
| 16 | Async / parallel / batch | ✅ | Parallel fold, concurrent batch consumer |
| 17 | Benchmarks & complexity | 🟡 | Complexity table; JMH backlog |
| 18 | Monitoring | ✅ | Prometheus + alerts + Grafana |
| 19 | CI/CD | ✅ | GitHub Actions + coverage gate |
| 20 | Dockerfile | ✅ | Multi-stage, non-root, healthcheck |
| 21 | Postman | ✅ | `postman_collection.json` |

## Backlog
- Testcontainers Kafka integration test for the ingest→decision path.
- Redis/Postgres feature-store adapter with explicit sharding + TTL windows.
- Champion/challenger policy routing + shadow scoring.
- Real LLM/agentic decisioner with tool-calling for signal retrieval.
- JMH microbenchmarks for fold and decision throughput.
