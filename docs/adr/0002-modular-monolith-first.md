# ADR-0002: Modular monolith first

**Status:** Accepted · **Date:** 2026-12-28

## Context
The target vision lists a gateway, identity service and more. One developer, no load yet.

## Problem
How many deployables should we start with?

## Options considered
1. Microservices from the start
2. Modular monolith, extract later
3. Unstructured monolith

## Decision
Option 2. The agent is separate from Phase 3 and the AI service from Phase 9.

## Reasoning
Boundaries can be learned and moved cheaply, with real transactions and one thing to debug.

## Trade-offs
No independent scaling or deployment at first; boundaries need enforcement.

## Consequences
Package-by-feature, ArchUnit rules, no gateway yet.
