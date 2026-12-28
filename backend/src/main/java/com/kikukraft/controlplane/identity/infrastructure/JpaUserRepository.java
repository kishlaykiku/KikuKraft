package com.kikukraft.controlplane.identity.infrastructure;

import com.kikukraft.controlplane.identity.domain.EmailAlreadyRegisteredException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;

@Repository
class JpaUserRepository implements UserRepository {

    private static final String UNIQUE_EMAIL_CONSTRAINT = "uq_users_email";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public boolean existsByEmail(String normalizedEmail) {
        return entityManager
                .createQuery("select count(u) from User u where u.email = :email", Long.class)
                .setParameter("email", normalizedEmail)
                .getSingleResult() > 0;
    }

    @Override
    public Optional<User> findByEmail(String normalizedEmail) {
        return entityManager
                .createQuery("select u from User u where u.email = :email", User.class)
                .setParameter("email", normalizedEmail)
                .getResultList() // not getResultStream(): it outlives the session outside a transaction
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(User.class, id));
    }

    @Override
    public void add(User user) {
        entityManager.persist(user);
        try {
            // Flush now so that a concurrent registration surfaces here, not at commit.
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            if (UNIQUE_EMAIL_CONSTRAINT.equals(e.getConstraintName())) {
                throw new EmailAlreadyRegisteredException();
            }
            throw e;
        }
    }
}
