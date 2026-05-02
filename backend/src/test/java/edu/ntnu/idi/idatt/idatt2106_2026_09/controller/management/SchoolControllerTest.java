package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.management;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.controller.ControllerTestSecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.CreateSchoolRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.SchoolResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.SecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.management.SchoolService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MVC tests for {@link SchoolController}.
 * Covers public bootstrap behavior, authenticated school lookup,
 * validation, JSON structure, and security gating.
 */
@WebMvcTest(SchoolController.class)
@Import({SecurityConfig.class, ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class SchoolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SchoolService schoolService;

    @MockitoBean
    private AuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Ensures school bootstrap returns a created response with the expected JSON body.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSchoolShouldReturnCreatedResponse() throws Exception {
        SchoolResponse response = new SchoolResponse(UUID.randomUUID(), "St. Olavs", authenticatedUser().getUsername());
        when(schoolService.createSchool(any(CreateSchoolRequest.class))).thenReturn(response);

        mockMvc.perform(post("/schools")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateSchoolRequest(
                                "St. Olavs",
                                "Ada",
                                "Lovelace",
                                "adalovce",
                                "Password123"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.schoolId").value(response.schoolId().toString()))
                .andExpect(jsonPath("$.schoolName").value("St. Olavs"))
                .andExpect(jsonPath("$.teacherUsername").value(response.teacherUsername()));
    }

    /**
     * Ensures invalid bootstrap payloads fail validation and do not reach the service layer.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSchoolShouldReturnBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/schools")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolName": "",
                                  "teacherFirstName": "",
                                  "teacherLastName": "",
                                  "teacherUsername": "not-a-username",
                                  "teacherPassword": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(schoolService, never()).createSchool(any());
    }

    /**
     * Ensures weak teacher passwords fail validation before bootstrap service logic runs.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSchoolShouldRejectPasswordWithoutUppercase() throws Exception {
        mockMvc.perform(post("/schools")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolName": "St. Olavs",
                                  "teacherFirstName": "Ada",
                                  "teacherLastName": "Lovelace",
                                  "teacherUsername": "adalovce",
                                  "teacherPassword": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(schoolService, never()).createSchool(any());
    }

    /**
     * Ensures authenticated users can fetch their own school data.
     *
     * @throws Exception if the request fails
     */
    @Test
    void getMySchoolShouldReturnSchoolForAuthenticatedUser() throws Exception {
        User user = authenticatedUser();
        UsernamePasswordAuthenticationToken authentication = authToken(user);
        SchoolResponse response = new SchoolResponse(
                user.getSchool().getSchoolId(),
                "St. Olavs",
                authenticatedUser().getUsername()
        );
        when(schoolService.getSchoolById(user.getSchool().getSchoolId())).thenReturn(response);
        when(authenticatedUserResolver.resolve(any(Authentication.class))).thenReturn(user);

        mockMvc.perform(get("/schools/me").with(authentication(authentication)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schoolId").value(user.getSchool().getSchoolId().toString()))
                .andExpect(jsonPath("$.schoolName").value("St. Olavs"));
    }

    /**
     * Ensures protected school lookup is not publicly accessible.
     *
     * @throws Exception if the request fails
     */
    @Test
    void getMySchoolShouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/schools/me"))
                .andExpect(status().isForbidden());
    }

    /**
     * Helper method to authenticate the user
     * @return the authenticated user
     */
    private User authenticatedUser() {
        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());

        SystemRole role = SystemRole.TEACHER;

        User user = new User();
        ReflectionTestUtils.setField(user, "username", "adalovce");
        user.setSchool(school);
        user.setRole(role);
        user.setActive(true);
        return user;
    }

    /**
     * Helper method to create authentication token for a user
     * @param user the acting user
     * @return the granted authority token
     */
    private UsernamePasswordAuthenticationToken authToken(User user) {
        return new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );
    }
}
