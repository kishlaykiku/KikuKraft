package com.kikukraft.controlplane.workspace.application;

import com.kikukraft.controlplane.workspace.domain.WorkspaceNotFoundException;
import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The single gate for workspace-scoped data. Every use case that takes a workspace ID
 * from a request calls this before doing anything else.
 */
@Service
public class WorkspaceAccess {

    private final WorkspaceRepository workspaces;

    public WorkspaceAccess(WorkspaceRepository workspaces) {
        this.workspaces = workspaces;
    }

    /**
     * @param userId      taken from the verified token, never from the request
     * @param workspaceId untrusted input
     * @throws WorkspaceNotFoundException if the user is not a member
     */
    @Transactional(readOnly = true)
    public WorkspaceSummary requireMember(UUID userId, UUID workspaceId) {
        return workspaces.findMembership(userId, workspaceId)
                .map(m -> new WorkspaceSummary(m.workspaceId(), m.workspaceName(), m.role().name()))
                .orElseThrow(WorkspaceNotFoundException::new);
    }
}
