# ER model

Phase 1 tables: USERS, WORKSPACES, WORKSPACE_MEMBERS, REFRESH_TOKENS, AUDIT_EVENTS.
Later: MINECRAFT_SERVERS (Phase 2), NODES (Phase 3).

```mermaid
erDiagram
    USERS ||--o{ WORKSPACE_MEMBERS : joins
    WORKSPACES ||--|{ WORKSPACE_MEMBERS : has
    USERS ||--o{ REFRESH_TOKENS : owns
    WORKSPACES ||--o{ AUDIT_EVENTS : records
    WORKSPACES ||--o{ MINECRAFT_SERVERS : owns
    NODES |o--o{ MINECRAFT_SERVERS : hosts

    USERS {
        uuid id PK
        text email UK "stored lowercase"
        text password_hash
        text display_name
        text status
        timestamptz created_at
    }
    WORKSPACES {
        uuid id PK
        text name
        timestamptz created_at
    }
    WORKSPACE_MEMBERS {
        uuid workspace_id PK, FK
        uuid user_id PK, FK
        text role "OWNER in MVP"
        timestamptz created_at
    }
    REFRESH_TOKENS {
        uuid id PK
        uuid user_id FK
        uuid family_id
        text token_hash UK
        timestamptz created_at
        timestamptz expires_at
        timestamptz family_expires_at
        timestamptz used_at
        timestamptz revoked_at
    }
    AUDIT_EVENTS {
        uuid id PK
        uuid workspace_id FK "null for account events"
        uuid actor_user_id FK "null if unknown"
        text action
        text outcome
        text correlation_id
        timestamptz occurred_at
    }
    MINECRAFT_SERVERS {
        uuid id PK
        uuid workspace_id FK
        uuid node_id FK
        text name
        text mc_version
        int memory_mb
        text desired_state
        text observed_state
        timestamptz eula_accepted_at
        bigint version
    }
    NODES {
        uuid id PK
        text name
        text credential_hash
        timestamptz last_seen_at
    }
```
