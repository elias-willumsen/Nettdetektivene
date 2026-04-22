package edu.ntnu.idi.idatt.idatt2106_2026_09.integration.auth;

import com.fasterxml.jackson.databind.JsonNode;
import edu.ntnu.idi.idatt.idatt2106_2026_09.integration.IntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end integration tests for school bootstrap and authentication flows.
 * These tests exercise the real HTTP layer, security configuration,
 * token issuance, token rotation, and school-scoped protected endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth-flow-it;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "security.jwt.secret=integration-test-jwt-secret-with-32-characters"
})
@ActiveProfiles("test")
@Sql(scripts = "/db.migration/auth-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/db.migration/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class AuthFlowIntegrationTest extends IntegrationTestSupport {

    /**
     * Verifies that school bootstrap provisions a usable teacher account,
     * and that the issued JWT grants access to school-scoped endpoints.
     *
     * @throws Exception if any request fails
     */
    @Test
    void bootstrapLoginAndProtectedReadsShouldWorkEndToEnd() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher") + "@example.no";

        JsonNode bootstrapResponse = bootstrapSchool(schoolName, teacherUsername);
        UUID schoolId = UUID.fromString(bootstrapResponse.get("schoolId").asText());

        JsonNode loginResponse = login(teacherUsername, TEACHER_PASSWORD);
        String accessToken = loginResponse.get("accessToken").asText();

        mockMvc.perform(get("/schools/me")
                        .header(AUTHORIZATION, bearer(accessToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schoolId").value(schoolId.toString()))
                .andExpect(jsonPath("$.schoolName").value(schoolName))
                .andExpect(jsonPath("$.teacherUsername").isNotEmpty());
        assertThat(loginResponse.get("role").asText()).isEqualTo("TEACHER");
    }

    /**
     * Verifies that refresh rotates the refresh token and rejects reuse of the old token.
     *
     * @throws Exception if any request fails
     */
    @Test
    void refreshShouldRotateTokenAndRejectReuseOfOldToken() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher") + "@example.no";
        bootstrapSchool(schoolName, teacherUsername);

        JsonNode loginResponse = login(teacherUsername, TEACHER_PASSWORD);
        String originalRefreshToken = loginResponse.get("refreshToken").asText();

        String refreshPayload = """
                {
                  "refreshToken": "%s"
                }
                """.formatted(originalRefreshToken);

        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode refreshResponse = readJson(refreshResult);
        String rotatedRefreshToken = refreshResponse.get("refreshToken").asText();

        assertThat(rotatedRefreshToken).isNotEqualTo(originalRefreshToken);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshPayload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    /**
     * Verifies that logout revokes the submitted refresh token and prevents future refresh.
     *
     * @throws Exception if any request fails
     */
    @Test
    void logoutShouldRevokeRefreshTokenWithoutAccessToken() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher") + "@example.no";
        bootstrapSchool(schoolName, teacherUsername);

        JsonNode loginResponse = login(teacherUsername, TEACHER_PASSWORD);
        String refreshToken = loginResponse.get("refreshToken").asText();

        String payload = """
                {
                  "refreshToken": "%s"
                }
                """.formatted(refreshToken);

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    /**
     * Verifies that invalid credentials are rejected with a standardized unauthorized response.
     *
     * @throws Exception if any request fails
     */
    @Test
    void loginShouldRejectWrongPassword() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher") + "@example.com";
        bootstrapSchool(schoolName, teacherUsername);

        String payload = """
                {
                  "schoolName": "%s",
                  "username": "%s",
                  "password": "WrongPassword123!"
                }
                """.formatted(schoolName, teacherUsername);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }
}
