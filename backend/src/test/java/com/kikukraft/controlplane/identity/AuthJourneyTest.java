package com.kikukraft.controlplane.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.kikukraft.controlplane.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Register, log in and call /me as a real client would. Deliberately not @Transactional:
 * a test transaction keeps the persistence session open and hides session-lifetime bugs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthJourneyTest {

    private static final String EMAIL = "journey@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    @AfterEach
    void removeCommittedData() {
        jdbc.sql("""
                        DELETE FROM workspaces WHERE id IN (
                            SELECT m.workspace_id FROM workspace_members m
                            JOIN users u ON u.id = m.user_id WHERE u.email = ?)""")
                .param(EMAIL)
                .update();
        jdbc.sql("DELETE FROM users WHERE email = ?").param(EMAIL).update();
    }

    @Test
    void registeredUserCanLogInAndReadTheirProfile() throws Exception {
        String credentials = """
                {"email": "%s", "password": "correct horse battery", "displayName": "Journey"}"""
                .formatted(EMAIL);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials))
                .andExpect(status().isCreated());

        String login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(login, "$.accessToken");

        mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.workspaces[0].role").value("OWNER"));
    }
}
