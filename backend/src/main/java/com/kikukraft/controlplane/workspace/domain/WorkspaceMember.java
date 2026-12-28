package com.kikukraft.controlplane.workspace.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workspace_members")
public class WorkspaceMember {

    @EmbeddedId
    private WorkspaceMemberId id;

    @Enumerated(EnumType.STRING)
    private WorkspaceRole role;

    @Column(name = "created_at")
    private Instant createdAt;

    protected WorkspaceMember() {
        // required by JPA
    }

    private WorkspaceMember(WorkspaceMemberId id, WorkspaceRole role) {
        this.id = id;
        this.role = role;
        this.createdAt = Instant.now();
    }

    public static WorkspaceMember owner(UUID workspaceId, UUID userId) {
        return new WorkspaceMember(new WorkspaceMemberId(workspaceId, userId), WorkspaceRole.OWNER);
    }
}
