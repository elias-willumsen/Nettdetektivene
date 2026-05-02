package edu.ntnu.idi.idatt.idatt2106_2026_09.integration.classroom;

import com.fasterxml.jackson.databind.JsonNode;
import edu.ntnu.idi.idatt.idatt2106_2026_09.integration.IntegrationTestSupport;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for classroom member management.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:classroom-members-it;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "security.jwt.secret=integration-test-jwt-secret-with-32-characters"
})
@ActiveProfiles("test")
@Sql(scripts = "/db.migration/h2-classroom-defaults.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ClassroomMembersIntegrationTest extends IntegrationTestSupport {

    /**
     * Verifies that a teacher can add and remove pupils and co-teachers to a classroom.
     * @throws Exception if any request fails
     */
    @Test
    void listPupilsShouldReturnClassroomPupils() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher");
        bootstrapSchool(schoolName, teacherUsername);

        JsonNode loginResponse = login(schoolName, teacherUsername, TEACHER_PASSWORD);
        String accessToken = loginResponse.get("accessToken").asText();

        School school = getSchool(schoolName);
        User pupil = createUserInSchool(
                school,
                "Eva",
                "Elev",
                uniqueValue("pupil"),
                PUPIL_PASSWORD,
                "PUPIL"
        );

        UUID classroomId = createClassroom(accessToken, "Klasse 3A");
        addPupil(accessToken, classroomId, pupil.getUsername());

        mockMvc.perform(get("/classrooms/{classroomId}/pupils", classroomId)
                        .header(AUTHORIZATION, bearer(accessToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value(pupil.getUsername()));
    }

    /**
     * Verifies that a teacher can add and remove pupils and co-teachers to a classroom.
     * @throws Exception if any request fails
     */
    @Test
    void listTeachersShouldReturnClassroomTeachers() throws Exception {
        String schoolName = uniqueValue("no");
        String teacherUsername = uniqueValue("teacher");
        bootstrapSchool(schoolName, teacherUsername);

        JsonNode loginResponse = login(schoolName, teacherUsername, TEACHER_PASSWORD);
        String accessToken = loginResponse.get("accessToken").asText();

        School school = getSchool(schoolName);
        User coTeacher = createUserInSchool(
                school,
                "Ola",
                "Lærer",
                uniqueValue("teacher"),
                TEACHER_PASSWORD,
                "TEACHER"
        );

        UUID classroomId = createClassroom(accessToken, "Klasse 3B");
        addTeacher(accessToken, classroomId, coTeacher.getUsername());

        mockMvc.perform(get("/classrooms/{classroomId}/teachers", classroomId)
                        .header(AUTHORIZATION, bearer(accessToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].username",
                        containsInAnyOrder(teacherUsername, coTeacher.getUsername())));
    }

    /**
     * Creates a classroom with the given title.
     * @param accessToken the access token of the teacher
     * @param title the title of the classroom
     * @return the ID of the created classroom
     * @throws Exception if the request fails
     */
    private UUID createClassroom(String accessToken, String title) throws Exception {
        String payload = """
                {
                  "title": "%s",
                  "description": ""
                }
                """.formatted(title);

        MvcResult result = mockMvc.perform(post("/classrooms")
                        .header(AUTHORIZATION, bearer(accessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = readJson(result);
        return UUID.fromString(response.get("id").asText());
    }

    /**
     * Adds a pupil to a classroom.
     * @param accessToken the access token of the teacher
     * @param classroomId the ID of the classroom
     * @param username the username of the pupil
     * @throws Exception if the request fails
     */
    private void addPupil(String accessToken, UUID classroomId, String username) throws Exception {
        String payload = """
                {
                  "username": "%s"
                }
                """.formatted(username);

        mockMvc.perform(post("/classrooms/{classroomId}/pupils", classroomId)
                        .header(AUTHORIZATION, bearer(accessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());
    }

    /**
     * Adds a teacher to a classroom.
     * @param accessToken the access token of the teacher
     * @param classroomId the ID of the classroom
     * @param username the username of the teacher
     * @throws Exception if the request fails
     */
    private void addTeacher(String accessToken, UUID classroomId, String username) throws Exception {
        String payload = """
                {
                  "username": "%s"
                }
                """.formatted(username);

        mockMvc.perform(post("/classrooms/{classroomId}/teachers", classroomId)
                        .header(AUTHORIZATION, bearer(accessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());
    }
}
