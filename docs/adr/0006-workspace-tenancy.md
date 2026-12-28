# ADR-0006: Workspace tenancy from day one

**Status:** Accepted · **Date:** 2026-12-28

## Context
Multi-tenancy and RBAC are goals.

## Problem
Do servers belong to users or to a tenant?

## Options considered
1. Owned by user, add tenants later
2. Owned by workspace, one personal workspace per user
3. Separate database or schema per tenant

## Decision
Option 2.

## Reasoning
Retrofitting tenancy means changing every query and permission check.

## Trade-offs
One extra table and join before it is visibly useful.

## Consequences
Tenant resources carry `workspace_id`; every lookup filters on it.
