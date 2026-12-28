package com.kikukraft.controlplane.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kikukraft.controlplane.TestcontainersConfiguration;
import com.kikukraft.controlplane.workspace.domain.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Deliberately not @Transactional: the real commit/rollback is what is being tested.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RegistrationAtomicityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    @MockitoBean
    private WorkspaceRepository workspaces;

    @Test
    void noUserIsLeftBehindWhenTheWorkspaceCannotBeCreated() throws Exception {
        doThrow(new IllegalStateException("database detail that must not leak"))
                .when(workspaces).add(any(), any());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "rollback@example.com", "password": "correct horse battery", "displayName": "R"}"""))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong"));

        int users = jdbc.sql("SELECT count(*) FROM users WHERE email = 'rollback@example.com'")
                .query(Integer.class)
                .single();
        assertThat(users).isZero();
    }
}
