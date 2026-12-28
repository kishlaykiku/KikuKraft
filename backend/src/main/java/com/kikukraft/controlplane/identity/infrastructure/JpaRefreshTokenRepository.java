package com.kikukraft.controlplane.identity.infrastructure;

import com.kikukraft.controlplane.identity.domain.RefreshToken;
import com.kikukraft.controlplane.identity.domain.RefreshTokenRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaRefreshTokenRepository implements RefreshTokenRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void add(RefreshToken token) {
        entityManager.persist(token);
    }

    @Override
    public Optional<RefreshToken> findByHashForUpdate(String tokenHash) {
        return entityManager
                .createQuery("select t from RefreshToken t where t.tokenHash = :hash", RefreshToken.class)
                .setParameter("hash", tokenHash)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public void revokeFamily(UUID familyId, Instant now) {
        entityManager
                .createQuery("""
                        update RefreshToken t set t.revokedAt = :now
                        where t.familyId = :familyId and t.revokedAt is null""")
                .setParameter("now", now)
                .setParameter("familyId", familyId)
                .executeUpdate();
    }
}
