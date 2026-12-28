# Not introduced yet

| Technology | Why not now | Introduce when |
|---|---|---|
| Microservices | One developer, unproven boundaries; adds network failure and deployment cost | A split criterion is met |
| Spring Cloud Gateway | Only one backend to route to | A second public service exists |
| Kafka | No workflow needs durable async fan-out | Phase 6: audit, notifications, metrics or backup events |
| Redis | PostgreSQL and in-memory rate limiting suffice for one instance | More than one backend instance, or measured need |
| MinIO / object storage | No files to store | Phase 5. See note below |
| Prometheus, Grafana | Nothing meaningful to chart yet | Phase 8 (Actuator and logs from Phase 1) |
| Kubernetes | Compose covers one host | Scheduling needs that the agent model cannot meet |
| Terraform, AWS | Local architecture not proven | Phase 12 |
| AI service, LLM, pgvector | No operational data or tools for it to use | Phase 9 |
| WebSockets | No live data yet | Phase 4 |
| Separate identity server (e.g. Keycloak) | Building auth is a learning goal | External SSO is required |

## Object storage note
The original plan named MinIO. Its community repository was archived on 25 April 2026. Keep the plan "S3-compatible API behind our own `BackupStorage` interface" and choose the product by ADR in Phase 5 (candidates to evaluate: SeaweedFS, Garage, RustFS).
