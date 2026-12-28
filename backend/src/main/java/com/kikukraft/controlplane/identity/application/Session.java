package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.AccessToken;
import java.time.Duration;

public record Session(AccessToken accessToken, String refreshToken, Duration refreshLifetime) {

    @Override
    public String toString() {
        return "Session[redacted]";
    }
}
