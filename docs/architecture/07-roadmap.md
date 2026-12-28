# Roadmap

| Phase | Outcome | Exit check | Status |
|---|---|---|---|
| 0 | Foundation docs and decisions | Proposed ADRs confirmed | 🟢 Done |
| 1 | Auth and workspaces | Phase 1 plan done | 🟡 In progress (1.0) |
| 2 | Server records, lifecycle rules, `ServerRuntime` interface with a fake adapter | State machine tested without Docker | ⚪ |
| 3 | Agent runs real containers | Start/stop from API; agent authenticated | ⚪ |
| 4 | Dashboard, console, players, metrics, WebSockets | MVP demo passes | ⚪ |
| 5 | Files and backups | Restore is tested, not only backup | ⚪ |
| 6 | Kafka, outbox pattern | A lost consumer loses no events | ⚪ |
| 7 | Multi-node scheduling | Placement respects capacity | ⚪ |
| 8 | Metrics, dashboards, alerts | An injected crash is detected | ⚪ |
| 9 | AI copilot and incident detective | Destructive tools require approval | ⚪ |
| 10 | Hardening | Threat model reviewed, load and failure tests | ⚪ |
| 11 | Full CI/CD (basic CI exists from Phase 1) | Releasable artifacts, scans | ⚪ |
| 12 | Cloud and infrastructure as code | Environment rebuilt from code | ⚪ |

**Why Phase 2 uses a fake runtime:** server management comes before the agent, and the control plane must never drive Docker directly. The interface lets us build the rules first and plug the agent in later.

**Keeping it current:** at the end of each phase, update status, move what was learned into ADRs, and re-plan only the next phase in detail.
