package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.application.CurrentUser;
import com.kikukraft.controlplane.identity.application.GetCurrentUser;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
class MeController {

    private final GetCurrentUser getCurrentUser;

    MeController(GetCurrentUser getCurrentUser) {
        this.getCurrentUser = getCurrentUser;
    }

    @GetMapping
    CurrentUser me(@AuthenticationPrincipal Jwt token) {
        // The user comes from the verified token, never from a request parameter.
        return getCurrentUser.byId(UUID.fromString(token.getSubject()));
    }
}
