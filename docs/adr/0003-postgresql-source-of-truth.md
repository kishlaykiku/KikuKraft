# ADR-0003: PostgreSQL as source of truth

**Status:** Accepted · **Date:** 2026-12-28

## Context
Users, memberships and servers are relational.

## Problem
Where does authoritative data live?

## Options considered
1. PostgreSQL
2. MySQL
3. Document database

## Decision
PostgreSQL, with Flyway migrations.

## Reasoning
Transactions, constraints, JSON support and a later pgvector option.

## Trade-offs
Vertical scaling limits, irrelevant at this size.

## Consequences
Caches are always rebuildable from PostgreSQL.
