package com.kikukraft.controlplane.workspace.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceRepository {

    List<Membership> findMembershipsOf(UUID userId);

    Optional<Membership> findMembership(UUID userId, UUID workspaceId);

    void add(Workspace workspace, WorkspaceMember owner);
}
