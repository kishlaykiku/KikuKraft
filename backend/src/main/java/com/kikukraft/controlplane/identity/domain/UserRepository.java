package com.kikukraft.controlplane.identity.domain;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(String normalizedEmail);

    Optional<User> findById(UUID id);

    boolean existsByEmail(String normalizedEmail);

    /**
     * @throws EmailAlreadyRegisteredException if another account already uses the email
     */
    void add(User user);
}
