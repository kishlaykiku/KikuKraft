package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.AccessTokenIssuer;
import com.kikukraft.controlplane.identity.domain.RefreshToken;
import com.kikukraft.controlplane.identity.domain.RefreshTokenRepository;
import com.kikukraft.controlplane.identity.domain.RefreshTokenSecrets;
import com.kikukraft.controlplane.identity.domain.User;
import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@EnableConfigurationProperties(SessionProperties.class)
public class StartSession {

    private final RefreshTokenRepository refreshTokens;
    private final AccessTokenIssuer accessTokens;
    private final SessionProperties properties;

    public StartSession(RefreshTokenRepository refreshTokens,
                        AccessTokenIssuer accessTokens,
                        SessionProperties properties) {
        this.refreshTokens = refreshTokens;
        this.accessTokens = accessTokens;
        this.properties = properties;
    }

    @Transactional
    public Session startFor(User user) {
        Instant now = Instant.now();
        String secret = RefreshTokenSecrets.generate();
        RefreshToken token = RefreshToken.startFamily(user.getId(), RefreshTokenSecrets.hash(secret),
                now, properties.idleLifetime(), properties.absoluteLifetime());
        refreshTokens.add(token);
        return new Session(accessTokens.issueFor(user), secret, Duration.between(now, token.getExpiresAt()));
    }
}
