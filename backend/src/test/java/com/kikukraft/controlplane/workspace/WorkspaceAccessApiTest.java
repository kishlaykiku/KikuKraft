package com.kikukraft.controlplane.workspace;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.kikukraft.controlplane.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Tenant isolation: two real users, each with their own workspace. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class WorkspaceAccessApiTest {

    private static final String OWNER = "owner@example.com";
    private static final String OUTSIDER = "outsider@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    private String ownerToken;
    private String outsiderToken;
    private String ownerWorkspaceId;

    @BeforeEach
    void createTwoUsers() throws Exception {
        ownerToken = registerAndLogin(OWNER);
        outsiderToken = registerAndLogin(OUTSIDER);

        String me = mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + ownerToken))
                .andReturn().getResponse().getContentAsString();
        ownerWorkspaceId = JsonPath.read(me, "$.workspaces[0].id");
    }

    @AfterEach
    void removeCommittedData() {
        for (String email : new String[] {OWNER, OUTSIDER}) {
            jdbc.sql("""
                            DELETE FROM workspaces WHERE id IN (
                                SELECT m.workspace_id FROM workspace_members m
                                JOIN users u ON u.id = m.user_id WHERE u.email = ?)""")
                    .param(email)
                    .update();
            jdbc.sql("DELETE FROM users WHERE email = ?").param(email).update();
        }
    }

    @Test
    void memberCanReadTheirWorkspace() throws Exception {
        workspace(ownerToken, ownerWorkspaceId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownerWorkspaceId))
                .andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    void someoneElsesWorkspaceLooksLikeOneThatDoesNotExist() throws Exception {
        for (String id : new String[] {ownerWorkspaceId, UUID.randomUUID().toString()}) {
            workspace(outsiderToken, id)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Workspace not found"));
        }
    }

    @Test
    void requiresAToken() throws Exception {
        mockMvc.perform(get("/api/v1/workspaces/{id}", ownerWorkspaceId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAMalformedId() throws Exception {
        workspace(ownerToken, "not-a-uuid").andExpect(status().isBadRequest());
    }

    private String registerAndLogin(String email) throws Exception {
        String body = """
                {"email": "%s", "password": "correct horse battery", "displayName": "Tenant"}"""
                .formatted(email);
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        String login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(login, "$.accessToken");
    }

    private ResultActions workspace(String token, String id) throws Exception {
        return mockMvc.perform(get("/api/v1/workspaces/{id}", id).header("Authorization", "Bearer " + token));
    }
}
