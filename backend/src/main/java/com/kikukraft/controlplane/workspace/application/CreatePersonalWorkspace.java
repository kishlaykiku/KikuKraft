package com.kikukraft.controlplane.workspace.application;

import com.kikukraft.controlplane.workspace.domain.Workspace;
import com.kikukraft.controlplane.workspace.domain.WorkspaceMember;
import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreatePersonalWorkspace {

    private final WorkspaceRepository workspaces;

    public CreatePersonalWorkspace(WorkspaceRepository workspaces) {
        this.workspaces = workspaces;
    }

    /** Only valid as part of the caller's transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public PersonalWorkspace createFor(UUID userId, String displayName) {
        Workspace workspace = Workspace.personalFor(displayName);
        workspaces.add(workspace, WorkspaceMember.owner(workspace.getId(), userId));
        return new PersonalWorkspace(workspace.getId(), workspace.getName());
    }
}
