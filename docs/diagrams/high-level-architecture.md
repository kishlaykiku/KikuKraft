# High-level architecture

Solid = MVP. Dashed = later.

```mermaid
flowchart LR
    U([User]) --> FE[Angular app]
    FE -->|HTTPS, WebSocket| CP[Control plane<br/>Spring Boot modular monolith]
    CP --> DB[(PostgreSQL)]
    CP -->|authenticated, typed operations| AG[Minecraft Agent]
    AG --> D[Docker Engine]
    D --> MC1[Minecraft server A]
    D --> MC2[Minecraft server B]

    CP -.-> K[Kafka]
    CP -.-> OS[(Object storage)]
    AI[AI service] -.->|permissioned tools| CP

    classDef ui fill:#bfdbfe,stroke:#1d4ed8,color:#000
    classDef app fill:#bbf7d0,stroke:#15803d,color:#000
    classDef infra fill:#fed7aa,stroke:#c2410c,color:#000
    classDef later fill:#e5e7eb,stroke:#6b7280,color:#000,stroke-dasharray:4 4
    class FE ui
    class CP app
    class DB,AG,D,MC1,MC2 infra
    class K,OS,AI later
```
