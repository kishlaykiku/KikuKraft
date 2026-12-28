package com.kikukraft.controlplane.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kikukraft.controlplane.TestcontainersConfiguration;
import com.kikukraft.controlplane.identity.domain.EmailAlreadyRegisteredException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class RegistrationApiTest {

    private static final String PASSWORD = "correct horse battery";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private UserRepository users;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void createsUserWithHashedPasswordAndOwnedWorkspace() throws Exception {
        register(" Steve@Example.com ", PASSWORD, "Steve")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("steve@example.com"))
                .andExpect(jsonPath("$.workspace.name").value("Steve's workspace"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        entityManager.flush();
        String hash = jdbc.sql("SELECT password_hash FROM users WHERE email = 'steve@example.com'")
                .query(String.class)
                .single();
        String role = jdbc.sql("""
                        SELECT m.role FROM workspace_members m
                        JOIN users u ON u.id = m.user_id
                        WHERE u.email = 'steve@example.com'""")
                .query(String.class)
                .single();

        assertThat(hash).startsWith("$argon2id$").doesNotContain(PASSWORD);
        assertThat(role).isEqualTo("OWNER");
    }

    @Test
    void rejectsAnEmailAlreadyInUseWhateverItsCase() throws Exception {
        register("alex@example.com", PASSWORD, "Alex").andExpect(status().isCreated());

        register("ALEX@example.com", PASSWORD, "Alex")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void databaseConstraintAlsoRejectsADuplicate() {
        users.add(User.register("sam@example.com", "hash", "Sam"));

        org.assertj.core.api.Assertions
                .assertThatThrownBy(() -> users.add(User.register("sam@example.com", "hash", "Sam")))
                .isInstanceOf(EmailAlreadyRegisteredException.class);
    }

    @Test
    void rejectsAShortPasswordWithoutEchoingIt() throws Exception {
        register("alex@example.com", "short-pw", "Alex")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[0].rejectedValue").doesNotExist());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void keepsASafeCorrelationIdAndReplacesAnUnsafeOne() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register").header("X-Correlation-Id", "abc-123"))
                .andExpect(header().string("X-Correlation-Id", "abc-123"));

        String returned = mockMvc.perform(post("/api/v1/auth/register").header("X-Correlation-Id", "bad value\n"))
                .andReturn()
                .getResponse()
                .getHeader("X-Correlation-Id");

        assertThat(returned).isNotEqualTo("bad value\n").hasSize(36);
    }

    private ResultActions register(String email, String password, String displayName) throws Exception {
        String body = """
                {"email": "%s", "password": "%s", "displayName": "%s"}"""
                .formatted(email, password, displayName);
        return mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
