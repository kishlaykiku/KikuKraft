package com.kikukraft.controlplane.workspace.domain;

public interface WorkspaceRepository {

    void add(Workspace workspace, WorkspaceMember owner);
}
