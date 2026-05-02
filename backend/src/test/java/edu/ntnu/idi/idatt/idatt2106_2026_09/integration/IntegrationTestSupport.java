package edu.ntnu.idi.idatt.idatt2106_2026_09.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.RefreshTokenRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Shared helper methods for backend integration tests.
 * Provides test data setup, JSON helpers, and database cleanup
 * while keeping each integration test focused on its scenario.
 */
@ActiveProfiles("test")
@Sql(scripts = "/db.migration/auth-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/db.migration/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public abstract class IntegrationTestSupport {

    /** Standard password used for bootstrap admin login flows in integration tests. */
    protected static final String TEACHER_PASSWORD = "TeacherPass123!";

    /** Standard password used for seeded staff users in integration tests. */
    protected static final String PUPIL_PASSWORD = "PupilPass123!";

    /** Authorization header name used in authenticated requests. */
    protected static final String AUTHORIZATION = "Authorization";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected SchoolRepository schoolRepository;

    @Autowired
    protected RefreshTokenRepository refreshTokenRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    /**
     * Removes persisted test data after each integration test.
     * The deletion order respects foreign-key relationships.
     */
    @AfterEach
    protected void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM classroom_pupils");
        jdbcTemplate.update("DELETE FROM classroom_teachers");
        jdbcTemplate.update("DELETE FROM classrooms");
        jdbcTemplate.update("DELETE FROM user_school_connector");
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        schoolRepository.deleteAll();
    }

    /**
     * Creates a unique string value with the given prefix for test isolation.
     *
     * @param prefix prefix to use
     * @return unique value using the prefix
     */
    protected String uniqueValue(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 4);
    }

    /**
     * Creates a school through the public bootstrap endpoint.
     *
     * @param schoolName unique school name
     * @param teacherUsername unique bootstrap username
     * @return parsed JSON response from the bootstrap endpoint
     * @throws Exception if the request fails
     */
    protected JsonNode bootstrapSchool(
            String schoolName,
            String teacherUsername
    ) throws Exception {
        String payload = """
                {
                  "schoolName": "%s",
                  "teacherFirstName": "Alice",
                  "teacherLastName": "Teacher",
                  "teacherUsername": "%s",
                  "teacherPassword": "%s"
                }
                """.formatted(schoolName, teacherUsername, TEACHER_PASSWORD);

        MvcResult result = mockMvc.perform(post("/schools")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        return readJson(result);
    }

    /**
     * Logs a user in through the public authentication endpoint.
     *
     * @param schoolName name of school
     * @param username username
     * @param password raw password
     * @return parsed JSON authentication response (contains accessToken, expiry, username, role)
     * @throws Exception if the request fails
     */
    protected JsonNode login(
            String schoolName,
            String username,
            String password
    ) throws Exception {
        MvcResult result = performLogin(schoolName, username, password);
        return readJson(result);
    }

    /**
     * Logs a user in and returns the raw refresh token value from the httpOnly cookie.
     *
     * @param schoolName name of school
     * @param username username
     * @param password raw password
     * @return refresh token cookie value, or {@code null} if the cookie was not set
     * @throws Exception if the request fails
     */
    protected String loginAndGetRefreshCookie(
            String schoolName,
            String username,
            String password
    ) throws Exception {
        MvcResult result = performLogin(schoolName, username, password);
        Cookie cookie = result.getResponse().getCookie("refresh_token");
        return cookie != null ? cookie.getValue() : null;
    }

    /**
     * Performs the login HTTP request and returns the raw {@link MvcResult}.
     *
     * @param schoolName name of school
     * @param username username
     * @param password raw password
     * @return raw MVC result
     * @throws Exception if the request fails
     */
    private MvcResult performLogin(
            String schoolName,
            String username,
            String password
    ) throws Exception {
        String payload = """
                {
                  "schoolName": "%s",
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(schoolName, username, password);

        return mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
    }

    /**
     * Finds a school by name or fails the test setup.
     *
     * @param schoolName school name
     * @return persisted school
     */
    protected School getSchool(String schoolName) {
        return schoolRepository.findBySchoolName(schoolName)
                .orElseThrow(() -> new IllegalStateException("School not found in test setup"));
    }

    /**
     * Creates a persisted user in the given school with a single role.
     *
     * @param firstName user first name
     * @param lastName user last name
     * @param username username
     * @param rawPassword raw password before hashing
     * @param roleName role to assign
     * @return persisted user
     */
    protected User createUserInSchool(
            School school,
            String firstName,
            String lastName,
            String username,
            String rawPassword,
            String roleName
    ) {
        User user = new User();
        user.setSchool(school);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        user.setRole(SystemRole.valueOf(roleName));
        user.setSchool(school);
        user.getSchools().add(school);
        return userRepository.save(user);
    }

    /**
     * Builds a bearer authorization header value for the given JWT.
     *
     * @param accessToken JWT access token
     * @return header value including the Bearer prefix
     */
    protected String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    /**
     * Parses a MockMvc result body as JSON.
     *
     * @param result MVC result to parse
     * @return parsed JSON payload
     * @throws Exception if parsing fails
     */
    protected JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
