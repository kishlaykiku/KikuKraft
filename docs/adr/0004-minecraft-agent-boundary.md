# ADR-0004: Minecraft Agent boundary

**Status:** Accepted · **Date:** 2026-12-28

## Context
Running servers needs host and Docker access, and game plugins are untrusted.

## Problem
Which component may touch the host?

## Options considered
1. Backend uses the Docker socket
2. Separate agent
3. Orchestrator such as Kubernetes

## Decision
A separate agent with a narrow, typed, authenticated API. No generic exec operation.

## Reasoning
Limits the blast radius of a backend compromise and prepares for multiple nodes.

## Trade-offs
Another process, a protocol and partial failures to handle.

## Consequences
Phase 2 codes against a `ServerRuntime` interface. Protocol gets its own ADR.
