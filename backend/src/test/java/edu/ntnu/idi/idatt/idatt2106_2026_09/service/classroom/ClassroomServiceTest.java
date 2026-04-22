package edu.ntnu.idi.idatt.idatt2106_2026_09.service.classroom;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.AddUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.ClassroomResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.CreateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.UpdateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.ClassroomNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.LastTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.NotAClassroomTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserAlreadyInClassroomException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom.ClassroomRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;

/**
 * Unit tests for {@link ClassroomService}.
 * All AC from issue #7 are covered.
 */
@ExtendWith(MockitoExtension.class)
class ClassroomServiceTest {

    @Mock private ClassroomRepository classroomRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private ClassroomService classroomService;

    private User teacher;
    private User student;
    private User coTeacher;
    private Classroom classroom;

    @BeforeEach
    void setUp() {
        teacher   = makeUser("teacher1",   SystemRole.TEACHER);
        coTeacher = makeUser("teacher2",   SystemRole.TEACHER);
        student   = makeUser("student1",   SystemRole.PUPIL);

        classroom = new Classroom();
        setId(classroom, 1L);
        classroom.setTitle("Klasse 3b");
        classroom.setDescription("Testrom");
        classroom.getTeachers().add(teacher);
    }

    // -- createClassroom -------------------------------------------------------

    @Test
    void createClassroom_shouldSaveAndReturnResponse() {
        when(classroomRepository.save(any())).thenAnswer(inv -> {
            Classroom c = inv.getArgument(0);
            setId(c, 1L);
            return c;
        });

        ClassroomResponse response = classroomService.createClassroom(
                new CreateClassroomRequest("Klasse 3b", "Beskrivelse"), teacher);

        assertNotNull(response);
        assertEquals("Klasse 3b", response.title());
        assertTrue(response.teacherUsernames().contains("teacher1"));
    }

    @Test
    void createClassroom_shouldAddCreatorAsTeacher() {
        when(classroomRepository.save(any())).thenAnswer(inv -> {
            Classroom c = inv.getArgument(0);
            setId(c, 2L);
            return c;
        });

        ClassroomResponse response = classroomService.createClassroom(
                new CreateClassroomRequest("Test", null), teacher);

        assertTrue(response.teacherUsernames().contains(teacher.getUsername()));
    }

    // -- getClassroomsForTeacher -----------------------------------------------

    @Test
    void getClassroomsForTeacher_shouldReturnTeacherClassrooms() {
        when(classroomRepository.findAllByTeacherUsername("teacher1"))
                .thenReturn(List.of(classroom));

        List<ClassroomResponse> result = classroomService.getClassroomsForTeacher(teacher);

        assertEquals(1, result.size());
        assertEquals("Klasse 3b", result.get(0).title());
    }

    // -- getClassroom ----------------------------------------------------------

    @Test
    void getClassroom_byTeacher_shouldReturnResponse() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        ClassroomResponse response = classroomService.getClassroom(1L, teacher);

        assertEquals(1L, response.id());
    }

    @Test
    void getClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.getClassroom(1L, coTeacher));
    }

    @Test
    void getClassroom_withUnknownId_shouldThrowClassroomNotFoundException() {
        when(classroomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ClassroomNotFoundException.class,
                () -> classroomService.getClassroom(99L, teacher));
    }

    // -- updateClassroom -------------------------------------------------------

    @Test
    void updateClassroom_shouldUpdateTitleAndDescription() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.updateClassroom(
                1L, new UpdateClassroomRequest("Ny tittel", "Ny beskrivelse"), teacher);

        assertEquals("Ny tittel",       response.title());
        assertEquals("Ny beskrivelse",  response.description());
    }

    @Test
    void updateClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.updateClassroom(
                        1L, new UpdateClassroomRequest("X", null), coTeacher));
    }

    // -- addStudent ------------------------------------------------------------

    @Test
    void addStudent_shouldAddStudentToClassroom() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.addStudent(
                1L, new AddUserRequest("student1"), teacher);

        assertTrue(response.studentUsernames().contains("student1"));
    }

    @Test
    void addStudent_withUnknownUsername_shouldThrowUserNotFoundException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> classroomService.addStudent(1L, new AddUserRequest("ghost"), teacher));
    }

    @Test
    void addStudent_alreadyEnrolled_shouldThrowUserAlreadyInClassroomException() {
        classroom.getStudents().add(student);
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(student));

        assertThrows(UserAlreadyInClassroomException.class,
                () -> classroomService.addStudent(1L, new AddUserRequest("student1"), teacher));
    }

    @Test
    void addStudent_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.addStudent(1L, new AddUserRequest("student1"), coTeacher));
    }

    // -- removeStudent ---------------------------------------------------------

    @Test
    void removeStudent_shouldRemoveStudentFromClassroom() {
        classroom.getStudents().add(student);
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.removeStudent(1L, "student1", teacher);

        assertFalse(response.studentUsernames().contains("student1"));
    }

    @Test
    void removeStudent_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.removeStudent(1L, "student1", coTeacher));
    }

    // -- addTeacher ------------------------------------------------------------

    @Test
    void addTeacher_shouldAddCoTeacher() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher2")).thenReturn(Optional.of(coTeacher));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.addTeacher(
                1L, new AddUserRequest("teacher2"), teacher);

        assertTrue(response.teacherUsernames().contains("teacher2"));
    }

    @Test
    void addTeacher_withNonTeacherUser_shouldThrowIllegalArgumentException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(student));

        assertThrows(IllegalArgumentException.class,
                () -> classroomService.addTeacher(1L, new AddUserRequest("student1"), teacher));
    }

    @Test
    void addTeacher_alreadyInClassroom_shouldThrowUserAlreadyInClassroomException() {
        classroom.getTeachers().add(coTeacher);
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher2")).thenReturn(Optional.of(coTeacher));

        assertThrows(UserAlreadyInClassroomException.class,
                () -> classroomService.addTeacher(1L, new AddUserRequest("teacher2"), teacher));
    }

    @Test
    void addTeacher_withUnknownUsername_shouldThrowUserNotFoundException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> classroomService.addTeacher(1L, new AddUserRequest("ghost"), teacher));
    }

    // -- leaveClassroom --------------------------------------------------------

    @Test
    void leaveClassroom_withMultipleTeachers_shouldRemoveTeacher() {
        classroom.getTeachers().add(coTeacher);
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        classroomService.leaveClassroom(1L, teacher);

        assertFalse(classroom.getTeachers().stream()
                .anyMatch(t -> t.getUsername().equals("teacher1")));
    }

    @Test
    void leaveClassroom_asLastTeacher_shouldThrowLastTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(LastTeacherException.class,
                () -> classroomService.leaveClassroom(1L, teacher));
    }

    @Test
    void leaveClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.leaveClassroom(1L, coTeacher));
    }

    // -- deleteClassroom -------------------------------------------------------

    @Test
    void deleteClassroom_shouldCallRepositoryDelete() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        classroomService.deleteClassroom(1L, teacher);

        verify(classroomRepository, times(1)).delete(classroom);
    }

    @Test
    void deleteClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(1L)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.deleteClassroom(1L, coTeacher));
    }

    @Test
    void deleteClassroom_withUnknownId_shouldThrowClassroomNotFoundException() {
        when(classroomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ClassroomNotFoundException.class,
                () -> classroomService.deleteClassroom(99L, teacher));
    }

    // -- Helpers ---------------------------------------------------------------

    private User makeUser(String username, SystemRole role) {
        User u = new User();
        u.setRole(role);
        try {
            var f = User.class.getDeclaredField("username");
            f.setAccessible(true);
            f.set(u, username);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return u;
    }

    private void setId(Classroom c, Long id) {
        try {
            var f = Classroom.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(c, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
