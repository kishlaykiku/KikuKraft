package com.kikukraft.controlplane;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional // every test is rolled back
class SchemaMigrationTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void appliesVersionOne() {
        int applied = jdbc.sql("SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success")
                .query(Integer.class)
                .single();

        assertThat(applied).isEqualTo(1);
    }

    @Test
    void rejectsDuplicateEmail() {
        insertUser("steve@example.com");

        assertThatThrownBy(() -> insertUser("steve@example.com"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void rejectsEmailThatIsNotLowercase() {
        assertThatThrownBy(() -> insertUser("Steve@example.com"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsMembershipForUnknownWorkspace() {
        UUID userId = insertUser("alex@example.com");

        assertThatThrownBy(() -> insertMember(UUID.randomUUID(), userId, "OWNER"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsUnknownRole() {
        UUID userId = insertUser("alex@example.com");
        UUID workspaceId = insertWorkspace();

        assertThatThrownBy(() -> insertMember(workspaceId, userId, "SUPERUSER"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deletingUserRemovesMemberships() {
        UUID userId = insertUser("alex@example.com");
        insertMember(insertWorkspace(), userId, "OWNER");

        jdbc.sql("DELETE FROM users WHERE id = ?").param(userId).update();

        int memberships = jdbc.sql("SELECT count(*) FROM workspace_members WHERE user_id = ?")
                .param(userId)
                .query(Integer.class)
                .single();
        assertThat(memberships).isZero();
    }

    private UUID insertUser(String email) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO users (id, email, password_hash, display_name) VALUES (?, ?, ?, ?)")
                .params(id, email, "not-a-real-hash", "Test User")
                .update();
        return id;
    }

    private UUID insertWorkspace() {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO workspaces (id, name) VALUES (?, ?)")
                .params(id, "Test workspace")
                .update();
        return id;
    }

    private void insertMember(UUID workspaceId, UUID userId, String role) {
        jdbc.sql("INSERT INTO workspace_members (workspace_id, user_id, role) VALUES (?, ?, ?)")
                .params(workspaceId, userId, role)
                .update();
    }
}
