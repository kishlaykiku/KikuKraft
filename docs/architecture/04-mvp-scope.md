# MVP boundary

**MVP statement:** a signed-in user can create a Minecraft server, start it, watch its console, send a command, stop it and delete it, on one machine.

| 🟢 In | ⚪ Out (later) |
|---|---|
| Register, login, refresh, logout | Email verification, password reset, OAuth, MFA |
| Personal workspace per user | Inviting members, custom roles |
| Create, start, stop, restart, delete server | File manager, plugins, mods |
| Status, live console, send command | Player management UI, charts |
| One node, one agent | Scheduling, multi-node |
| Basic audit log | Audit UI |
| Docker Compose | Cloud, Kubernetes |
| | Backups, Kafka, notifications, AI |

Phases 1 to 4 deliver the MVP (Phase 4 only the console and status parts).

**Acceptance demo:** a fresh clone, one documented set of commands, then the whole MVP statement works in a browser. A second user cannot see or control the first user's server.

**Not safe for public hosting:** the MVP runs locally. Public exposure waits for Phase 10.
