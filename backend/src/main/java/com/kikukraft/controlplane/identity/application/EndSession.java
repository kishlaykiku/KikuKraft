package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.RefreshTokenRepository;
import com.kikukraft.controlplane.identity.domain.RefreshTokenSecrets;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EndSession {

    private final RefreshTokenRepository refreshTokens;

    public EndSession(RefreshTokenRepository refreshTokens) {
        this.refreshTokens = refreshTokens;
    }

    /** Safe to repeat: an unknown or missing token is simply ignored. */
    @Transactional
    public void end(String presented) {
        if (presented == null) {
            return;
        }
        refreshTokens.findByHashForUpdate(RefreshTokenSecrets.hash(presented))
                .ifPresent(token -> refreshTokens.revokeFamily(token.getFamilyId(), Instant.now()));
    }
}
