package com.kikukraft.controlplane.identity.domain;

/** Password rules from ADR-0005: length only, no composition rules. */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 12;
    public static final int MAX_LENGTH = 128;

    private PasswordPolicy() {
    }
}
