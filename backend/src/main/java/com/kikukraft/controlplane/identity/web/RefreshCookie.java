package com.kikukraft.controlplane.identity.web;

import java.time.Duration;
import org.springframework.http.ResponseCookie;

final class RefreshCookie {

    static final String NAME = "kk_refresh";
    private static final String PATH = "/api/v1/auth";

    private RefreshCookie() {
    }

    static String issue(String value, Duration lifetime) {
        return build(value, lifetime);
    }

    static String clear() {
        return build("", Duration.ZERO);
    }

    private static String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)      // JavaScript cannot read it
                .secure(true)        // HTTPS only (Chrome and Firefox also allow localhost)
                .sameSite("Strict")  // not sent on requests started by other sites
                .path(PATH)          // only sent to the auth endpoints
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
