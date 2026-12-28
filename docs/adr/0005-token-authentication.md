# ADR-0005: Token authentication

**Status:** Accepted · **Date:** 2026-12-28

## Context
An Angular app calls a Spring Boot API.

## Problem
How are sessions kept secure?

## Options considered
1. Server sessions with cookie: simple, easy revocation
2. JWT access token plus rotating refresh token
3. External identity provider

## Decision
Option 2: RS256 access token (15 min) held in memory; opaque refresh token, hashed in the database, in an HttpOnly, Secure, SameSite=Strict cookie limited to `/api/v1/auth`; rotated on use with reuse detection. Passwords: Argon2id, 12 to 128 characters.

## Reasoning
Meets the project's JWT goal and lets other components verify tokens with a public key. Option 1 would also be a sound, simpler choice.

## Trade-offs
An issued access token stays valid until expiry. Concurrent refreshes must be serialized in the client. Registration reveals whether an email exists until email verification is added.

## Consequences
Signing keys come from configuration, never Git. Local development uses the Angular proxy so requests are same-origin.
