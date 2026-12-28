# System architecture

## Goal
Let a user create and operate Minecraft servers safely from a browser, then add AI-assisted operations on top.

## Shape
A **modular monolith control plane** plus, from Phase 3, a separate **Minecraft Agent**. See [ADR-0002](../adr/0002-modular-monolith-first.md) and the [diagram](../diagrams/high-level-architecture.md).

| Part | Responsibility | From |
|---|---|---|
| 🔵 Angular app | UI, holds access token in memory | Phase 1 |
| 🟢 Control plane (Spring Boot) | Identity, workspaces, server records, authorization, audit | Phase 1 |
| 🟠 PostgreSQL | Source of truth | Phase 1 |
| 🟠 Agent | The only component that talks to Docker | Phase 3 |
| 🟠 Minecraft containers | One per server, isolated, resource limited | Phase 3 |
| ⚪ AI service | Calls explicit, permissioned tools on the control plane | Phase 9 |

## Principles
- The control plane **decides**; the agent **executes**.
- The control plane never touches the host or the Docker socket.
- Every request is authorized against a workspace, not just authenticated.
- The AI gets the same authorization checks as a user, plus human approval for destructive tools. It never gets a shell.

## Split criteria (when to extract a service)
Extract a module only if at least one is true: it needs independent scaling, a different runtime (AI in Python), a different trust boundary (agent), or independent failure isolation that we can show we need.
