package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.workspace.application.WorkspaceSummary;
import java.util.List;
import java.util.UUID;

public record CurrentUser(UUID id, String email, String displayName, List<WorkspaceSummary> workspaces) {
}
