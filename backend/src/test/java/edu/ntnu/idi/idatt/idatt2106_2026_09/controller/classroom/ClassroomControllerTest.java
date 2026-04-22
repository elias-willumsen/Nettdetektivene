package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.classroom;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.AddUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.ClassroomResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.CreateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.UpdateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.ClassroomNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.LastTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.NotAClassroomTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserAlreadyInClassroomException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.classroom.ClassroomService;

/**
 * Web-layer slice tests for {@link ClassroomController}.
 */
@WebMvcTest(ClassroomController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ClassroomControllerTest {

    private static final UUID CLASSROOM_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID UNKNOWN_CLASSROOM_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174099");

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private ClassroomService classroomService;
    @MockitoBean private AuthenticatedUserResolver userResolver;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserRepository userRepository;

    private User teacher;
    private ClassroomResponse sampleResponse;

    @BeforeEach
    void setUp() throws Exception {
        teacher = new User();
        var f = User.class.getDeclaredField("username");
        f.setAccessible(true);
        f.set(teacher, "teacher1");
        teacher.setRole(SystemRole.TEACHER);

        sampleResponse = new ClassroomResponse(
                CLASSROOM_ID, "Klasse 3b", "Beskrivelse",
                Set.of("teacher1"), Set.of(),
                LocalDateTime.now(), LocalDateTime.now());

        when(userResolver.resolve(any(Authentication.class))).thenReturn(teacher);
    }

    // -- POST /classrooms ------------------------------------------------------

    @Test
    void createClassroom_shouldReturn201() throws Exception {
        when(classroomService.createClassroom(any(), any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/classrooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateClassroomRequest("Klasse 3b", "Beskrivelse"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Klasse 3b"));
    }

    @Test
    void createClassroom_withBlankTitle_shouldReturn400() throws Exception {
        mockMvc.perform(post("/classrooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    // -- GET /classrooms -------------------------------------------------------

    @Test
    void listClassrooms_shouldReturn200WithList() throws Exception {
        when(classroomService.getClassroomsForTeacher(any())).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/classrooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(CLASSROOM_ID.toString()));
    }

    // -- GET /classrooms/{id} --------------------------------------------------

    @Test
    void getClassroom_shouldReturn200() throws Exception {
        when(classroomService.getClassroom(eq(CLASSROOM_ID), any())).thenReturn(sampleResponse);

        mockMvc.perform(get("/classrooms/" + CLASSROOM_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Klasse 3b"));
    }

    @Test
    void getClassroom_notFound_shouldReturn404() throws Exception {
        when(classroomService.getClassroom(eq(UNKNOWN_CLASSROOM_ID), any()))
                .thenThrow(new ClassroomNotFoundException(UNKNOWN_CLASSROOM_ID));

        mockMvc.perform(get("/classrooms/" + UNKNOWN_CLASSROOM_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void getClassroom_notTeacher_shouldReturn403() throws Exception {
        when(classroomService.getClassroom(eq(CLASSROOM_ID), any()))
                .thenThrow(new NotAClassroomTeacherException("teacher1", CLASSROOM_ID));

        mockMvc.perform(get("/classrooms/" + CLASSROOM_ID))
                .andExpect(status().isForbidden());
    }

    // -- PUT /classrooms/{id} --------------------------------------------------

    @Test
    void updateClassroom_shouldReturn200() throws Exception {
        ClassroomResponse updated = new ClassroomResponse(
                CLASSROOM_ID, "Ny tittel", "Ny beskrivelse",
                Set.of("teacher1"), Set.of(),
                LocalDateTime.now(), LocalDateTime.now());
        when(classroomService.updateClassroom(eq(CLASSROOM_ID), any(), any())).thenReturn(updated);

        mockMvc.perform(put("/classrooms/" + CLASSROOM_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateClassroomRequest("Ny tittel", "Ny beskrivelse"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ny tittel"));
    }

    @Test
    void updateClassroom_withBlankTitle_shouldReturn400() throws Exception {
        mockMvc.perform(put("/classrooms/" + CLASSROOM_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    // -- POST /classrooms/{id}/students ----------------------------------------

    @Test
    void addStudent_shouldReturn200() throws Exception {
        ClassroomResponse withStudent = new ClassroomResponse(
                CLASSROOM_ID, "Klasse 3b", null,
                Set.of("teacher1"), Set.of("student1"),
                LocalDateTime.now(), LocalDateTime.now());
        when(classroomService.addStudent(eq(CLASSROOM_ID), any(), any())).thenReturn(withStudent);

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("student1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentUsernames[0]").value("student1"));
    }

    @Test
    void addStudent_userNotFound_shouldReturn404() throws Exception {
        when(classroomService.addStudent(eq(CLASSROOM_ID), any(), any()))
                .thenThrow(new UserNotFoundException("ghost"));

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("ghost"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void addStudent_alreadyEnrolled_shouldReturn409() throws Exception {
        when(classroomService.addStudent(eq(CLASSROOM_ID), any(), any()))
                .thenThrow(new UserAlreadyInClassroomException("student1", CLASSROOM_ID));

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("student1"))))
                .andExpect(status().isConflict());
    }

    // -- DELETE /classrooms/{id}/students/{username} ---------------------------

    @Test
    void removeStudent_shouldReturn200() throws Exception {
        when(classroomService.removeStudent(eq(CLASSROOM_ID), eq("student1"), any())).thenReturn(sampleResponse);

        mockMvc.perform(delete("/classrooms/" + CLASSROOM_ID + "/students/student1"))
                .andExpect(status().isOk());
    }

    // -- POST /classrooms/{id}/teachers ----------------------------------------

    @Test
    void addTeacher_shouldReturn200() throws Exception {
        ClassroomResponse withCoTeacher = new ClassroomResponse(
                CLASSROOM_ID, "Klasse 3b", null,
                Set.of("teacher1", "teacher2"), Set.of(),
                LocalDateTime.now(), LocalDateTime.now());
        when(classroomService.addTeacher(eq(CLASSROOM_ID), any(), any())).thenReturn(withCoTeacher);

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("teacher2"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherUsernames.length()").value(2));
    }

    @Test
    void addTeacher_notTeacherRole_shouldReturn400() throws Exception {
        when(classroomService.addTeacher(eq(CLASSROOM_ID), any(), any()))
                .thenThrow(new IllegalArgumentException("does not have TEACHER role"));

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("student1"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addTeacher_alreadyInClassroom_shouldReturn409() throws Exception {
        when(classroomService.addTeacher(eq(CLASSROOM_ID), any(), any()))
                .thenThrow(new UserAlreadyInClassroomException("teacher2", CLASSROOM_ID));

        mockMvc.perform(post("/classrooms/" + CLASSROOM_ID + "/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddUserRequest("teacher2"))))
                .andExpect(status().isConflict());
    }

    // -- DELETE /classrooms/{id}/leave -----------------------------------------

    @Test
    void leaveClassroom_shouldReturn204() throws Exception {
        doNothing().when(classroomService).leaveClassroom(eq(CLASSROOM_ID), any());

        mockMvc.perform(delete("/classrooms/" + CLASSROOM_ID + "/leave"))
                .andExpect(status().isNoContent());
    }

    @Test
    void leaveClassroom_lastTeacher_shouldReturn409() throws Exception {
        doThrow(new LastTeacherException(CLASSROOM_ID))
                .when(classroomService).leaveClassroom(eq(CLASSROOM_ID), any());

        mockMvc.perform(delete("/classrooms/" + CLASSROOM_ID + "/leave"))
                .andExpect(status().isConflict());
    }

    // -- DELETE /classrooms/{id} -----------------------------------------------

    @Test
    void deleteClassroom_shouldReturn204() throws Exception {
        doNothing().when(classroomService).deleteClassroom(eq(CLASSROOM_ID), any());

        mockMvc.perform(delete("/classrooms/" + CLASSROOM_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteClassroom_notFound_shouldReturn404() throws Exception {
        doThrow(new ClassroomNotFoundException(UNKNOWN_CLASSROOM_ID))
                .when(classroomService).deleteClassroom(eq(UNKNOWN_CLASSROOM_ID), any());

        mockMvc.perform(delete("/classrooms/" + UNKNOWN_CLASSROOM_ID))
                .andExpect(status().isNotFound());
    }
}
