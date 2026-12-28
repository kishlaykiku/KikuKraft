package com.kikukraft.controlplane.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "family_id")
    private UUID familyId;

    @Column(name = "token_hash")
    private String tokenHash;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "family_expires_at")
    private Instant familyExpiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected RefreshToken() {
        // required by JPA
    }

    private RefreshToken(UUID userId, UUID familyId, String tokenHash,
                         Instant now, Duration idleLifetime, Instant familyExpiresAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.familyId = familyId;
        this.tokenHash = tokenHash;
        this.createdAt = now;
        this.familyExpiresAt = familyExpiresAt;
        Instant idleExpiry = now.plus(idleLifetime);
        this.expiresAt = idleExpiry.isBefore(familyExpiresAt) ? idleExpiry : familyExpiresAt;
    }

    /** The first token of a login. */
    public static RefreshToken startFamily(UUID userId, String tokenHash, Instant now,
                                           Duration idleLifetime, Duration absoluteLifetime) {
        return new RefreshToken(userId, UUID.randomUUID(), tokenHash,
                now, idleLifetime, now.plus(absoluteLifetime));
    }

    /** Marks this token as spent and returns its replacement, which never outlives the family. */
    public RefreshToken rotate(String successorHash, Instant now, Duration idleLifetime) {
        this.usedAt = now;
        return new RefreshToken(userId, familyId, successorHash, now, idleLifetime, familyExpiresAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getFamilyId() {
        return familyId;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
