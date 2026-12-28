package com.kikukraft.controlplane.identity.domain;

public interface UserRepository {

    boolean existsByEmail(String normalizedEmail);

    /**
     * @throws EmailAlreadyRegisteredException if another account already uses the email
     */
    void add(User user);
}
