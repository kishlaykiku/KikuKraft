package com.kikukraft.controlplane.identity.infrastructure;

import com.kikukraft.controlplane.identity.domain.EmailAlreadyRegisteredException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
