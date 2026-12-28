# API guidelines

- Base path `/api/v1`. JSON, camelCase. Plural nouns.
- DTOs only; entities are never serialized.
- Errors: `application/problem+json` (RFC 9457) with `type`, `title`, `status`, `detail`, `correlationId`, and `errors[]` for field validation. No stack traces.
- Status codes: 200, 201, 202, 204, 400, 401, 403, 404, 409, 429.
- Resources outside your workspace return 404.
- Lists: `?page=0&size=20&sort=createdAt,desc`, maximum size 100.
- Operations that create or trigger work accept `Idempotency-Key` (Phase 2).
- Contract published with OpenAPI from Phase 1.

## Phase 1 endpoints (planned)
| Method | Path | Auth | Success | Errors |
|---|---|---|---|---|
| POST | `/auth/register` | none | 201 | 400, 409, 429 |
| POST | `/auth/login` | none | 200 access token + refresh cookie | 400, 401, 429 |
| POST | `/auth/refresh` | cookie | 200 new pair | 401, 429 |
| POST | `/auth/logout` | cookie | 204 | none (idempotent) |
| GET | `/me` | bearer | 200 user and workspaces | 401 |

## Phase 2 sketch
`/workspaces/{workspaceId}/servers` (GET, POST), `.../{serverId}` (GET, DELETE), `.../{serverId}/actions/{start|stop|restart}` (POST, 202).
