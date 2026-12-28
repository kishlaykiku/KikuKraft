package com.kikukraft.controlplane.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.kikukraft.controlplane.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

// Not @Transactional: what is committed after a failed request is the point of these tests.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SessionApiTest {

    private static final String EMAIL = "session@example.com";
    private static final String CREDENTIALS = """
            {"email": "session@example.com", "password": "correct horse battery", "displayName": "Session"}""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void register() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREDENTIALS));
    }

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
    void loginSetsAProtectedCookieAndStoresOnlyItsHash() throws Exception {
        MockHttpServletResponse response = login();

        assertThat(response.getHeader("Set-Cookie"))
                .contains("HttpOnly", "Secure", "SameSite=Strict", "Path=/api/v1/auth");
        String secret = response.getCookie("kk_refresh").getValue();
        String stored = jdbc.sql("""
                        SELECT t.token_hash FROM refresh_tokens t
                        JOIN users u ON u.id = t.user_id WHERE u.email = ?""")
                .param(EMAIL)
                .query(String.class)
                .single();
        assertThat(stored).hasSize(64).isNotEqualTo(secret);
    }

    @Test
    void refreshRotatesTheToken() throws Exception {
        Cookie first = login().getCookie("kk_refresh");

        MockHttpServletResponse refreshed = refresh(first);

        assertThat(refreshed.getStatus()).isEqualTo(200);
        assertThat(refreshed.getContentAsString()).contains("accessToken");
        assertThat(refreshed.getCookie("kk_refresh").getValue()).isNotEqualTo(first.getValue());
    }

    @Test
    void reusingASpentTokenEndsTheWholeSession() throws Exception {
        Cookie first = login().getCookie("kk_refresh");
        Cookie second = refresh(first).getCookie("kk_refresh");

        assertThat(refresh(first).getStatus()).isEqualTo(401);
        assertThat(refresh(second).getStatus()).isEqualTo(401);
    }

    @Test
    void simultaneousRefreshesCannotBothSucceed() throws Exception {
        Cookie cookie = login().getCookie("kk_refresh");

        List<Integer> statuses;
        try (var executor = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> results = IntStream.range(0, 2)
                    .mapToObj(i -> executor.submit(() -> refresh(cookie).getStatus()))
                    .toList();
            statuses = List.of(results.get(0).get(), results.get(1).get());
        }

        assertThat(statuses).containsExactlyInAnyOrder(200, 401);
    }

    @Test
    void logoutEndsTheSessionAndCanBeRepeated() throws Exception {
        Cookie cookie = login().getCookie("kk_refresh");

        MockHttpServletResponse loggedOut = logout(cookie);

        assertThat(loggedOut.getStatus()).isEqualTo(204);
        assertThat(loggedOut.getHeader("Set-Cookie")).contains("Max-Age=0");
        assertThat(refresh(cookie).getStatus()).isEqualTo(401);
        assertThat(logout(cookie).getStatus()).isEqualTo(204);
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Cookie cookie = login().getCookie("kk_refresh");
        jdbc.sql("""
                        UPDATE refresh_tokens SET expires_at = now() - interval '1 minute'
                        WHERE user_id = (SELECT id FROM users WHERE email = ?)""")
                .param(EMAIL)
                .update();

        assertThat(refresh(cookie).getStatus()).isEqualTo(401);
    }

    @Test
    void disabledAccountCannotRefresh() throws Exception {
        Cookie cookie = login().getCookie("kk_refresh");
        jdbc.sql("UPDATE users SET status = 'DISABLED' WHERE email = ?").param(EMAIL).update();

        assertThat(refresh(cookie).getStatus()).isEqualTo(401);
    }

    @Test
    void missingCookieIsRejected() throws Exception {
        assertThat(mockMvc.perform(post("/api/v1/auth/refresh")).andReturn().getResponse().getStatus())
                .isEqualTo(401);
    }

    @Test
    void anotherSiteCannotUseTheCookie() throws Exception {
        Cookie cookie = login().getCookie("kk_refresh");

        int foreign = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(cookie)
                        .header("Origin", "https://evil.example"))
                .andReturn().getResponse().getStatus();
        int ours = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(cookie)
                        .header("Origin", "http://localhost:4200"))
                .andReturn().getResponse().getStatus();

        assertThat(foreign).isEqualTo(403);
        assertThat(ours).isEqualTo(200);
    }

    private MockHttpServletResponse login() throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREDENTIALS))
                .andReturn().getResponse();
    }

    private MockHttpServletResponse refresh(Cookie cookie) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/refresh").cookie(cookie)).andReturn().getResponse();
    }

    private MockHttpServletResponse logout(Cookie cookie) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/logout").cookie(cookie)).andReturn().getResponse();
    }
}
