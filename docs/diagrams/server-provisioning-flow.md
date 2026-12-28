# Server provisioning flow (planned, Phases 2-3)

The protocol direction between control plane and agent is still open.

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as Control plane
    participant D as PostgreSQL
    participant A as Agent
    participant K as Docker
    U->>C: create server
    C->>C: authorize, validate, check quota
    C->>D: save as PROVISIONING
    C-->>U: 202 Accepted
    C->>A: provision (typed request)
    A->>K: create limited, non-root container
    A-->>C: success or failure
    C->>D: STOPPED or FAILED
    U->>C: get status
```
