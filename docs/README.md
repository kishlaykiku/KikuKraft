# KikuKraft documentation

## Colour key (used across all docs and diagrams)
| Colour | Layer / meaning |
|---|---|
| 🔵 Blue | Presentation: Angular, REST controllers, WebSocket handlers |
| 🟢 Green | Application: use cases, transactions, authorization checks |
| 🟡 Yellow | Domain: business rules and state |
| 🟠 Orange | Infrastructure: database, Docker, external systems |
| 🔴 Red | Security boundary |
| ⚪ Grey | Planned, not built yet |

## Index
- `architecture/` 01 repository structure, 02 system architecture, 03 system design, 04 MVP scope, 05 Phase 1 plan, 06 deferred technologies, 07 roadmap
- `adr/` architecture decision records
- `api/` API guidelines and endpoint contracts
- `diagrams/` high-level, ER model, authentication, server provisioning

## Rule
A change to architecture, API or schema updates its document in the same pull request.
