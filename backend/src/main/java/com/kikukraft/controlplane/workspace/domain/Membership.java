package com.kikukraft.controlplane.workspace.domain;

import java.util.UUID;

public record Membership(UUID workspaceId, String workspaceName, WorkspaceRole role) {
}
