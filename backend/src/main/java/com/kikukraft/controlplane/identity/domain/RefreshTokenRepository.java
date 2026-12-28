package com.kikukraft.controlplane.identity.domain;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {

    void add(RefreshToken token);

    /** Locks the row until the transaction ends, so one token cannot be rotated twice. */
    Optional<RefreshToken> findByHashForUpdate(String tokenHash);

    void revokeFamily(UUID familyId, Instant now);
}
