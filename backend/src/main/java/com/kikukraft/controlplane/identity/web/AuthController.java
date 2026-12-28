package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.application.EndSession;
import com.kikukraft.controlplane.identity.application.LoginCommand;
import com.kikukraft.controlplane.identity.application.LoginUser;
import com.kikukraft.controlplane.identity.application.RefreshSession;
import com.kikukraft.controlplane.identity.application.RegisterUser;
import com.kikukraft.controlplane.identity.application.RegisterUserCommand;
import com.kikukraft.controlplane.identity.application.RegisteredUser;
import com.kikukraft.controlplane.identity.application.Session;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final RegisterUser registerUser;

    private final LoginUser loginUser;
    private final RefreshSession refreshSession;
    private final EndSession endSession;

    AuthController(RegisterUser registerUser, LoginUser loginUser,
                   RefreshSession refreshSession, EndSession endSession) {
        this.registerUser = registerUser;
        this.loginUser = loginUser;
        this.refreshSession = refreshSession;
        this.endSession = endSession;
    }

    @PostMapping("/login")
    ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return signedIn(loginUser.login(new LoginCommand(request.email(), request.password())));
    }

    @PostMapping("/refresh")
    ResponseEntity<TokenResponse> refresh(
            @CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken) {
        return signedIn(refreshSession.refresh(refreshToken));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(
            @CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken) {
        endSession.end(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, RefreshCookie.clear())
                .build();
    }

    private static ResponseEntity<TokenResponse> signedIn(Session session) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        RefreshCookie.issue(session.refreshToken(), session.refreshLifetime()))
                .body(TokenResponse.bearer(session.accessToken()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    RegisteredUser register(@Valid @RequestBody RegisterRequest request) {
        return registerUser.register(
                new RegisterUserCommand(request.email(), request.password(), request.displayName()));
    }
}
