package com.kikukraft.controlplane.workspace.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workspaces")
public class Workspace {

    @Id
    private UUID id;

    private String name;

    @Column(name = "created_at")
    private Instant createdAt;

    protected Workspace() {
        // required by JPA
    }

    private Workspace(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.createdAt = Instant.now();
    }

    public static Workspace personalFor(String ownerDisplayName) {
        return new Workspace(ownerDisplayName + "'s workspace");
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
