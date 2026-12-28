package com.kikukraft.controlplane.identity.domain;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("Your session has ended. Sign in again");
    }
}
