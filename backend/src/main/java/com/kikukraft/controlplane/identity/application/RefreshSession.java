package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.AccessTokenIssuer;
import com.kikukraft.controlplane.identity.domain.InvalidRefreshTokenException;
import com.kikukraft.controlplane.identity.domain.RefreshToken;
import com.kikukraft.controlplane.identity.domain.RefreshTokenRepository;
import com.kikukraft.controlplane.identity.domain.RefreshTokenSecrets;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshSession {

    private static final Logger log = LoggerFactory.getLogger(RefreshSession.class);

    private final RefreshTokenRepository refreshTokens;
    private final UserRepository users;
    private final AccessTokenIssuer accessTokens;
    private final SessionProperties properties;

    public RefreshSession(RefreshTokenRepository refreshTokens,
                          UserRepository users,
                          AccessTokenIssuer accessTokens,
                          SessionProperties properties) {
        this.refreshTokens = refreshTokens;
        this.users = users;
        this.accessTokens = accessTokens;
        this.properties = properties;
    }

    // noRollbackFor matters: a revocation must be saved even though the request then fails.
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Session refresh(String presented) {
        if (presented == null) {
            throw new InvalidRefreshTokenException();
        }
        RefreshToken current = refreshTokens.findByHashForUpdate(RefreshTokenSecrets.hash(presented))
                .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = Instant.now();

        if (current.isRevoked() || current.isExpired(now)) {
            throw new InvalidRefreshTokenException();
        }
        if (current.isUsed()) {
            // Two holders of one token: we cannot tell the thief from the owner, so end both.
            refreshTokens.revokeFamily(current.getFamilyId(), now);
            log.warn("Refresh token reuse detected userId={} familyId={}",
                    current.getUserId(), current.getFamilyId());
            throw new InvalidRefreshTokenException();
        }

        User user = users.findById(current.getUserId()).filter(User::isActive).orElse(null);
        if (user == null) {
            refreshTokens.revokeFamily(current.getFamilyId(), now);
            throw new InvalidRefreshTokenException();
        }

        String secret = RefreshTokenSecrets.generate();
        RefreshToken successor = current.rotate(RefreshTokenSecrets.hash(secret), now, properties.idleLifetime());
        refreshTokens.add(successor);
        return new Session(accessTokens.issueFor(user), secret, Duration.between(now, successor.getExpiresAt()));
    }
}
