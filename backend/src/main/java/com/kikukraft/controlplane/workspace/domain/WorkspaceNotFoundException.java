package com.kikukraft.controlplane.workspace.domain;

/** Used both when a workspace does not exist and when the user is not a member. */
public class WorkspaceNotFoundException extends RuntimeException {

    public WorkspaceNotFoundException() {
        super("Workspace not found");
    }
}
