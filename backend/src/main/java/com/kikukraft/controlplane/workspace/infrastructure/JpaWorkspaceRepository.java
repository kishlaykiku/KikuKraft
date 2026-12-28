package com.kikukraft.controlplane.workspace.infrastructure;

import com.kikukraft.controlplane.workspace.domain.Membership;
import com.kikukraft.controlplane.workspace.domain.Workspace;
import com.kikukraft.controlplane.workspace.domain.WorkspaceMember;
import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaWorkspaceRepository implements WorkspaceRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Membership> findMembershipsOf(UUID userId) {
        return entityManager
                .createQuery("""
                        select new com.kikukraft.controlplane.workspace.domain.Membership(w.id, w.name, m.role)
                        from Workspace w, WorkspaceMember m
                        where m.id.workspaceId = w.id and m.id.userId = :userId
                        order by w.name""", Membership.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public void add(Workspace workspace, WorkspaceMember owner) {
        entityManager.persist(workspace);
        entityManager.persist(owner);
    }
}
