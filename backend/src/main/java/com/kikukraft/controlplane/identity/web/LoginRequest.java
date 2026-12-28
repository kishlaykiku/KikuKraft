package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.domain.PasswordPolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/** Only upper limits on the password: they stop oversized input from being hashed. */
public record LoginRequest(
        @NotBlank @Size(max = 254) String email,
        @NotEmpty @Size(max = PasswordPolicy.MAX_LENGTH) String password) {

    @Override
    public String toString() {
        return "LoginRequest[redacted]";
    }
}
