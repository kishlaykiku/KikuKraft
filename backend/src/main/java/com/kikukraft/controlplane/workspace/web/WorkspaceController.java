package com.kikukraft.controlplane.workspace.web;

import com.kikukraft.controlplane.workspace.application.WorkspaceAccess;
import com.kikukraft.controlplane.workspace.application.WorkspaceSummary;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces")
class WorkspaceController {

    private final WorkspaceAccess workspaceAccess;

    WorkspaceController(WorkspaceAccess workspaceAccess) {
        this.workspaceAccess = workspaceAccess;
    }

    @GetMapping("/{workspaceId}")
    WorkspaceSummary get(@AuthenticationPrincipal Jwt token, @PathVariable UUID workspaceId) {
        return workspaceAccess.requireMember(UUID.fromString(token.getSubject()), workspaceId);
    }
}
