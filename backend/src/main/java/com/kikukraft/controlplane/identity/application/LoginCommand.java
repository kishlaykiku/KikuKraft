package com.kikukraft.controlplane.identity.application;

public record LoginCommand(String email, String password) {

    @Override
    public String toString() {
        return "LoginCommand[redacted]";
    }
}
