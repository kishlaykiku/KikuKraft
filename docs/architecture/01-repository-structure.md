# Repository structure

One repository (monorepo), so a feature that touches UI, API and agent is one reviewable change.

```text
kikukraft/
├── README.md
├── .editorconfig  .gitattributes  .gitignore
├── docs/
│   ├── architecture/  adr/  api/  diagrams/
├── backend/            # Phase 1: Spring Boot control plane (one deployable)
├── frontend/           # Phase 1: Angular app
├── infra/compose/      # Phase 1: Docker Compose for local development
├── .github/workflows/  # Phase 1: build and test only
├── agent/              # Phase 3: Minecraft Agent
└── ai-service/         # Phase 9: Python/FastAPI
```
Folders are created when their phase starts. No empty placeholders.

## Backend layout: package by feature, then by layer
```text
backend/src/main/java/com/kikukraft/controlplane/
├── identity/          # users, login, tokens
│   ├── web/             🔵 controllers, request/response DTOs
│   ├── application/     🟢 use cases, transaction boundaries
│   ├── domain/          🟡 entities, rules, repository interfaces
│   └── infrastructure/  🟠 persistence, JWT, password hashing
├── workspace/         # tenancy and membership
├── audit/             # audit events
├── server/            # Phase 2
└── shared/            # error handling, correlation ID, security config
```

## Dependency rules
1. `web → application → domain`, and `infrastructure → domain`.
2. `domain` never imports web or infrastructure classes. JPA annotations on domain entities are accepted to avoid a duplicate mapping layer.
3. A module calls another only through that module's `application` package.
4. ArchUnit tests enforce rules 1 to 3 from Phase 1.
