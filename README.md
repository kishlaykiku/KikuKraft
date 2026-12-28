# KikuKraft
AI-powered Minecraft server hosting and operations platform.

> **Status:** Phase 1, increment 1.5 (workspace authorization).

## Run it locally
Needs JDK 25, Node 24 and Docker with Compose.

```bash
# 🟠 1. Database
cp infra/compose/.env.example infra/compose/.env   # then set POSTGRES_PASSWORD
docker compose -f infra/compose/compose.yaml up -d --wait

# 🔴 Once: create local signing keys (never commit them)
java scripts/GenerateDevKeys.java

# 🟢 2. Backend (terminal 2) -> http://localhost:8080/actuator/health
cd backend && ./mvnw spring-boot:run

# 🔵 3. Frontend (terminal 3) -> http://localhost:4200
cd frontend && npm ci && npm start
```
Tests: `./mvnw verify` in `backend/` (Docker must be running), `npm test` in `frontend/`.

## Start here
| Order | Document | Answers |
|---|---|---|
| 1 | [MVP scope](docs/architecture/04-mvp-scope.md) | What are we building first? |
| 2 | [System architecture](docs/architecture/02-system-architecture.md) | What are the parts? |
| 3 | [System design](docs/architecture/03-system-design.md) | Data, security, behaviour |
| 4 | [Phase 1 plan](docs/architecture/05-phase-1-plan.md) | What do we code next? |

Full index: [docs/README.md](docs/README.md)
