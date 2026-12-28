# Phase 1: authentication and authorization

**Goal:** secure accounts and workspace-scoped access that every later feature builds on.

**Dependencies:** JDK 25 (LTS), Node 24 LTS, Docker with Compose. Spring Boot 4.2.x, Angular 22.x, PostgreSQL 18. Pin exact patch versions when scaffolding.

ADR-0002, 0005 and 0006 are accepted.

**Status:** 🟢 1.0 and 1.1 done. 🟡 1.2 done once CI is green.

Paths below use `B/` = `backend/src/main/java/com/kikukraft/controlplane/`.

## Increments (one pull request each)
| # | Delivers | Main files | Proven by |
|---|---|---|---|
| 1.0 🟠 | Skeleton | `infra/compose/compose.yaml`, `infra/compose/.env.example`, `backend/pom.xml`, `B/ControlPlaneApplication.java`, `frontend/`, `.github/workflows/ci.yml` | App starts, health is UP, CI green |
| 1.1 🟠 | Schema | `backend/src/main/resources/db/migration/V1__identity_and_workspace.sql`, `backend/pom.xml` | Testcontainers migration test |
| 1.2 🟢 | Register + personal workspace | `B/identity/{web,application,domain,infrastructure}/`, `B/workspace/...`, `B/shared/error/`, `B/shared/logging/` (correlation ID), ArchUnit test | Success, duplicate email, weak password |
| 1.3 🔴 | Login + access token | `B/identity/infrastructure/security/`, `B/shared/security/SecurityConfig.java` | Wrong password and unknown user look identical |
| 1.4 🔴 | Refresh rotation + logout | `V2__refresh_tokens.sql`, refresh use cases | Reuse revokes the token family; expiry |
| 1.5 🔴 | Workspace authorization | `B/workspace/application/WorkspaceAccess.java` | Non-member gets 404 |
| 1.6 🔴 | Rate limit + audit | `B/shared/ratelimit/`, `B/audit/`, `V3__audit_events.sql` | 429 after limit; events written, no secrets |
| 1.7 🔵 | Angular auth | `frontend/src/app/core/auth/` (service, interceptor, guard), `frontend/src/app/features/auth/`, `proxy.conf.json` | Single refresh in flight; guard tests |
| 1.8 ⚪ | Docs | `docs/api/`, `docs/diagrams/` updated to match code, OpenAPI contract | Review |

## Definition of done (each increment)
- Unit tests for rules, integration tests against real PostgreSQL
- Input validated; errors follow the API guidelines
- No secrets in Git; ArchUnit and CI pass
- Docs updated
