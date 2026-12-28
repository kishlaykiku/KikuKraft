package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.domain.AccessToken;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {

    static TokenResponse bearer(AccessToken token) {
        return new TokenResponse(token.value(), "Bearer", token.lifetime().toSeconds());
    }

    @Override
    public String toString() {
        return "TokenResponse[redacted]";
    }
}
