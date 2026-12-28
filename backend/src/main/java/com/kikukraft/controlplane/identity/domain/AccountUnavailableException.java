package com.kikukraft.controlplane.identity.domain;

public class AccountUnavailableException extends RuntimeException {

    public AccountUnavailableException() {
        super("This account is not available");
    }
}
