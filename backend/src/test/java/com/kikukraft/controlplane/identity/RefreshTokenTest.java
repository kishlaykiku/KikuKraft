package com.kikukraft.controlplane.identity;

import static org.assertj.core.api.Assertions.assertThat;

import com.kikukraft.controlplane.identity.domain.RefreshToken;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {

    private static final Instant LOGIN = Instant.parse("2027-01-01T00:00:00Z");
    private static final Duration IDLE = Duration.ofDays(7);

    @Test
    void rotationNeverExtendsPastTheAbsoluteLifetime() {
        RefreshToken first = RefreshToken.startFamily(UUID.randomUUID(), "a", LOGIN, IDLE, Duration.ofDays(30));

        RefreshToken late = first.rotate("b", LOGIN.plus(Duration.ofDays(28)), IDLE);

        assertThat(first.isUsed()).isTrue();
        assertThat(late.getExpiresAt()).isEqualTo(LOGIN.plus(Duration.ofDays(30)));
        assertThat(late.getFamilyId()).isEqualTo(first.getFamilyId());
    }
}
