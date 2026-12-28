package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.workspace.application.PersonalWorkspace;
import java.util.UUID;

public record RegisteredUser(UUID id, String email, String displayName, PersonalWorkspace workspace) {
}
