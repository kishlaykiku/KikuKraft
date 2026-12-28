# API guidelines

- Base path `/api/v1`. JSON, camelCase. Plural nouns.
- DTOs only; entities are never serialized.
- Errors: `application/problem+json` (RFC 9457) with `type`, `title`, `status`, `detail`, `correlationId`, and `errors[]` for field validation. No stack traces.
- Status codes: 200, 201, 202, 204, 400, 401, 403, 404, 409, 429.
- Resources outside your workspace return 404.
- Lists: `?page=0&size=20&sort=createdAt,desc`, maximum size 100.
- Operations that create or trigger work accept `Idempotency-Key` (Phase 2).
- Contract published with OpenAPI by the end of Phase 1 (increment 1.8).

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

## Register (implemented, 1.2)
`POST /api/v1/auth/register`

| Field | Rules |
|---|---|
| `email` | Required, valid, at most 254 characters; stored lowercase |
| `password` | 12 to 128 characters, not trimmed |
| `displayName` | Required, at most 50 characters |

`201` response:
```json
{ "id": "uuid", "email": "steve@example.com", "displayName": "Steve",
  "workspace": { "id": "uuid", "name": "Steve's workspace" } }
```
Errors: `400` invalid input, `409` email already registered. Rate limiting (`429`) arrives in 1.6.

## Login (implemented, 1.3)
`POST /api/v1/auth/login` with `email` and `password`.

```json
{ "accessToken": "eyJ...", "tokenType": "Bearer", "expiresIn": 900 }
```
`401` for a wrong password, unknown email or disabled account, with the same message. Sets the refresh cookie. Rate limiting arrives in 1.6.

## Current user (implemented, 1.3)
`GET /api/v1/me` with `Authorization: Bearer <accessToken>`.

```json
{ "id": "uuid", "email": "steve@example.com", "displayName": "Steve",
  "workspaces": [ { "id": "uuid", "name": "Steve's workspace", "role": "OWNER" } ] }
```
`401` if the token is missing, invalid or expired.

## Refresh and logout (implemented, 1.4)
Both use the `kk_refresh` cookie (HttpOnly, Secure, SameSite=Strict, path `/api/v1/auth`) and no body.

| Endpoint | Success | Errors |
|---|---|---|
| `POST /api/v1/auth/refresh` | `200` new access token and a new cookie | `401` session ended, `403` origin not allowed |
| `POST /api/v1/auth/logout` | `204`, cookie cleared; safe to repeat | `403` origin not allowed |

- A session lasts 7 days without a refresh and at most 30 days in total.
- Each refresh token works once. Presenting a spent one revokes the whole session.
- Clients must run only one refresh at a time.
- Logout does not revoke an access token already issued; it expires within 15 minutes.

## Workspace (implemented, 1.5)
`GET /api/v1/workspaces/{workspaceId}` with a bearer token returns `{ "id", "name", "role" }`.
`400` malformed ID, `401` no valid token, `404` not found **or not a member**.

**Rule for every workspace-scoped use case:** call `WorkspaceAccess.requireMember` first, with the user ID from the token. Queries for tenant data also filter by `workspace_id`, so that a resource ID from another workspace is never returned.
