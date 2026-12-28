package com.kikukraft.controlplane.identity.application;

public record RegisterUserCommand(String email, String password, String displayName) {

    @Override
    public String toString() {
        return "RegisterUserCommand[redacted]";
    }
}
