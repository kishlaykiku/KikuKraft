package com.kikukraft.controlplane.identity.domain;

/** One exception for unknown email, wrong password and disabled account, so callers cannot tell them apart. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
