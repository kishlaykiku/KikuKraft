package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.application.LoginCommand;
import com.kikukraft.controlplane.identity.application.LoginUser;
import com.kikukraft.controlplane.identity.application.RegisterUser;
import com.kikukraft.controlplane.identity.application.RegisterUserCommand;
import com.kikukraft.controlplane.identity.application.RegisteredUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

    AuthController(RegisterUser registerUser, LoginUser loginUser) {
        this.registerUser = registerUser;
        this.loginUser = loginUser;
    }

    @PostMapping("/login")
    TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return TokenResponse.bearer(loginUser.login(new LoginCommand(request.email(), request.password())));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    RegisteredUser register(@Valid @RequestBody RegisterRequest request) {
        return registerUser.register(
                new RegisterUserCommand(request.email(), request.password(), request.displayName()));
    }
}
