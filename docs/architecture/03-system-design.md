# System design

## Quality targets for the MVP (design targets, not measurements)
| Area | Target |
|---|---|
| Scale | One node, about 10 servers, about 20 users |
| API latency | p95 under 300 ms, excluding server start/stop |
| Recovery | A control plane restart loses no server records and does not stop game servers |
| Security | Deny by default; cross-workspace access returns 404 |

## Data model
See the [ER diagram](../diagrams/er-model.md). UUID keys, `timestamptz` in UTC, schema changes only through Flyway migrations.

## Server lifecycle (Phase 2 onward)
```mermaid
stateDiagram-v2
    [*] --> PROVISIONING
    PROVISIONING --> STOPPED
    PROVISIONING --> FAILED
    STOPPED --> STARTING
    STARTING --> RUNNING
    STARTING --> FAILED
    RUNNING --> STOPPING
    STOPPING --> STOPPED
    RUNNING --> CRASHED
    CRASHED --> STARTING
    STOPPED --> DELETING
    FAILED --> DELETING
    DELETING --> [*]
```
- Store **desired** state (what the user asked) and **observed** state (what the agent reports) separately. Crash recovery compares them.
- Lifecycle actions are asynchronous: return `202 Accepted`, then report progress.
- Repeating `start` on a starting or running server does nothing harmful. Optimistic locking (`version`) stops concurrent transitions.

## Security design
| Threat | Control | Phase |
|---|---|---|
| Password theft | Argon2id hashes (19 MiB, 2 iterations, 1 thread), never logged | 1 |
| Token theft | 15 min access token, rotating refresh token, reuse detection | 1 |
| Brute force | Rate limit by IP and by account | 1 |
| Cross-tenant access | Workspace check in the application layer and in queries | 1 |
| CSRF | SameSite=Strict refresh cookie, Origin check | 1 |
| Docker socket abuse | Only the agent has it; it accepts typed operations only. Socket access is effectively root on the host | 3 |
| Command injection | Console input goes to the Minecraft console (stdin or RCON), never to a shell | 3-4 |
| Path traversal | Resolve and verify every path inside the server's root | 5 |
| Game server compromise (plugins are untrusted code) | Non-root, CPU and memory limits, dropped capabilities, separate network | 3 |

## Observability baseline (from Phase 1)
Structured JSON logs, `X-Correlation-Id` on every request, Spring Boot Actuator health checks. Dashboards come in Phase 8.

## Open questions
| Question | Decide by |
|---|---|
| Agent protocol: control plane calls agent, or agent dials out | Phase 3 |
| Which Minecraft distributions (vanilla, Paper) and versions | Phase 2 |
| How users accept the Minecraft EULA (must be explicit, recorded per server) | Phase 2 |
| Object storage product | Phase 5 |
