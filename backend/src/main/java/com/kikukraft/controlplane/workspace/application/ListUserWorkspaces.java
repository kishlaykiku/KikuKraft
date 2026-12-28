package com.kikukraft.controlplane.workspace.application;

import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListUserWorkspaces {

    private final WorkspaceRepository workspaces;

    public ListUserWorkspaces(WorkspaceRepository workspaces) {
        this.workspaces = workspaces;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceSummary> forUser(UUID userId) {
        return workspaces.findMembershipsOf(userId).stream()
                .map(m -> new WorkspaceSummary(m.workspaceId(), m.workspaceName(), m.role().name()))
                .toList();
    }
}
