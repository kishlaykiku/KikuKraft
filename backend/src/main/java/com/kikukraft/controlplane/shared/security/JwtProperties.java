package com.kikukraft.controlplane.shared.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

@ConfigurationProperties("kikukraft.security.jwt")
public record JwtProperties(
        Resource privateKeyLocation,
        Resource publicKeyLocation,
        String issuer,
        Duration accessTokenTtl) {
}
