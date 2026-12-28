# Authentication flow (planned, Phase 1)

```mermaid
sequenceDiagram
    participant B as Browser
    participant A as Control plane
    participant D as PostgreSQL
    B->>A: POST /auth/login
    A->>D: find user, verify Argon2id hash
    A->>D: store hashed refresh token (new family)
    A-->>B: access token (body) + refresh token (HttpOnly cookie)
    B->>A: API call with Bearer access token
    A-->>B: 401 when expired
    B->>A: POST /auth/refresh (cookie)
    A->>D: look up token hash
    alt valid and unused
        A->>D: mark used, store successor
        A-->>B: new access token + new cookie
    else already used (possible theft)
        A->>D: revoke whole family
        A-->>B: 401, sign in again
    end
```
