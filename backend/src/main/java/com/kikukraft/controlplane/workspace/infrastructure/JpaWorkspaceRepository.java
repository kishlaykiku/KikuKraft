package com.kikukraft.controlplane.workspace.infrastructure;

import com.kikukraft.controlplane.workspace.domain.Workspace;
import com.kikukraft.controlplane.workspace.domain.WorkspaceMember;
import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
class JpaWorkspaceRepository implements WorkspaceRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void add(Workspace workspace, WorkspaceMember owner) {
        entityManager.persist(workspace);
        entityManager.persist(owner);
    }
}
