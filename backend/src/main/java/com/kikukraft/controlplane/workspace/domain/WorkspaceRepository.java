package com.kikukraft.controlplane.workspace.domain;

import java.util.List;
import java.util.UUID;

public interface WorkspaceRepository {

    List<Membership> findMembershipsOf(UUID userId);

    void add(Workspace workspace, WorkspaceMember owner);
}
