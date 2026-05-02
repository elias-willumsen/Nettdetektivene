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
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserIsNotATeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserIsTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotInTeachersSchoolException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom.ClassroomRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;

import java.util.UUID;

/**
 * Unit tests for {@link ClassroomService}.
 * All AC from issue #7 are covered.
 */
@ExtendWith(MockitoExtension.class)
class ClassroomServiceTest {

    private static final UUID CLASSROOM_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID OTHER_CLASSROOM_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");
    private static final UUID UNKNOWN_CLASSROOM_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174099");
    private static final UUID SCHOOL_ID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    @Mock private ClassroomRepository classroomRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private ClassroomService classroomService;

    private User teacher;
    private User pupil;
    private User coTeacher;
    private Classroom classroom;
    private School school;

    @BeforeEach
    void setUp() {
        school = new School();
        school.setSchoolId(SCHOOL_ID);
        school.setSchoolName("Testskole");

        teacher   = makeUser("teacher1",   SystemRole.TEACHER);
        coTeacher = makeUser("teacher2",   SystemRole.TEACHER);
        pupil     = makeUser("pupil1",     SystemRole.PUPIL);

        classroom = new Classroom();
        setId(classroom, CLASSROOM_ID);
        classroom.setTitle("Klasse 3b");
        classroom.setDescription("Testrom");
        classroom.getTeachers().add(teacher);
    }

    // -- createClassroom -------------------------------------------------------

    @Test
    void createClassroom_shouldSaveAndReturnResponse() {
        when(classroomRepository.save(any())).thenAnswer(inv -> {
            Classroom c = inv.getArgument(0);
            setId(c, CLASSROOM_ID);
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
            setId(c, OTHER_CLASSROOM_ID);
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
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        ClassroomResponse response = classroomService.getClassroom(CLASSROOM_ID, teacher);

        assertEquals(CLASSROOM_ID, response.id());
    }

    @Test
    void getClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.getClassroom(CLASSROOM_ID, coTeacher));
    }

    @Test
    void getClassroom_withUnknownId_shouldThrowClassroomNotFoundException() {
        when(classroomRepository.findById(UNKNOWN_CLASSROOM_ID)).thenReturn(Optional.empty());

        assertThrows(ClassroomNotFoundException.class,
                () -> classroomService.getClassroom(UNKNOWN_CLASSROOM_ID, teacher));
    }

    // -- updateClassroom -------------------------------------------------------

    @Test
    void updateClassroom_shouldUpdateTitleAndDescription() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.updateClassroom(
                CLASSROOM_ID, new UpdateClassroomRequest("Ny tittel", "Ny beskrivelse"), teacher);

        assertEquals("Ny tittel",       response.title());
        assertEquals("Ny beskrivelse",  response.description());
    }

    @Test
    void updateClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.updateClassroom(
                        CLASSROOM_ID, new UpdateClassroomRequest("X", null), coTeacher));
    }

    // -- addPupil ------------------------------------------------------------

    @Test
    void addPupil_shouldAddPupilToClassroom() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("pupil1")).thenReturn(Optional.of(pupil));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.addPupil(
                CLASSROOM_ID, new AddUserRequest("pupil1"), teacher);

        assertTrue(response.pupilUsernames().contains("pupil1"));
    }

    @Test
    void addPupil_withUnknownUsername_shouldThrowUserNotFoundException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> classroomService.addPupil(CLASSROOM_ID, new AddUserRequest("ghost"), teacher));
    }

    @Test
    void addPupil_alreadyEnrolled_shouldThrowUserAlreadyInClassroomException() {
        classroom.getPupils().add(pupil);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("pupil1")).thenReturn(Optional.of(pupil));

        assertThrows(UserAlreadyInClassroomException.class,
                () -> classroomService.addPupil(CLASSROOM_ID, new AddUserRequest("pupil1"), teacher));
    }

    @Test
    void addPupil_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.addPupil(CLASSROOM_ID, new AddUserRequest("pupil1"), coTeacher));
    }

    @Test
    void addPupil_withTeacherRoleUser_shouldThrowUserIsTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher2")).thenReturn(Optional.of(coTeacher));

        assertThrows(UserIsTeacherException.class,
                () -> classroomService.addPupil(CLASSROOM_ID, new AddUserRequest("teacher2"), teacher));
    }

    @Test
    void addPupil_withUserFromDifferentSchool_shouldThrowUserNotInTeachersSchoolException() {
        School otherSchool = new School();
        otherSchool.setSchoolId(UUID.randomUUID());
        otherSchool.setSchoolName("Annen skole");
        User outsidePupil = makeUserInSchool("pupil2", SystemRole.PUPIL, otherSchool);

        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("pupil2")).thenReturn(Optional.of(outsidePupil));

        assertThrows(UserNotInTeachersSchoolException.class,
                () -> classroomService.addPupil(CLASSROOM_ID, new AddUserRequest("pupil2"), teacher));
    }

    // -- removePupil ---------------------------------------------------------

    @Test
    void removePupil_shouldRemovePupilFromClassroom() {
        classroom.getPupils().add(pupil);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.removePupil(CLASSROOM_ID, "pupil1", teacher);

        assertFalse(response.pupilUsernames().contains("pupil1"));
    }

    @Test
    void removePupil_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.removePupil(CLASSROOM_ID, "pupil1", coTeacher));
    }

    // -- addTeacher ------------------------------------------------------------

    @Test
    void addTeacher_shouldAddCoTeacher() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher2")).thenReturn(Optional.of(coTeacher));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ClassroomResponse response = classroomService.addTeacher(
                CLASSROOM_ID, new AddUserRequest("teacher2"), teacher);

        assertTrue(response.teacherUsernames().contains("teacher2"));
    }

    @Test
    void addTeacher_withNonTeacherUser_shouldThrowUserIsNotATeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("pupil1")).thenReturn(Optional.of(pupil));

        assertThrows(UserIsNotATeacherException.class,
                () -> classroomService.addTeacher(CLASSROOM_ID, new AddUserRequest("pupil1"), teacher));
    }

    @Test
    void addTeacher_alreadyInClassroom_shouldThrowUserAlreadyInClassroomException() {
        classroom.getTeachers().add(coTeacher);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher2")).thenReturn(Optional.of(coTeacher));

        assertThrows(UserAlreadyInClassroomException.class,
                () -> classroomService.addTeacher(CLASSROOM_ID, new AddUserRequest("teacher2"), teacher));
    }

    @Test
    void addTeacher_withUnknownUsername_shouldThrowUserNotFoundException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> classroomService.addTeacher(CLASSROOM_ID, new AddUserRequest("ghost"), teacher));
    }

    @Test
    void addTeacher_withUserFromDifferentSchool_shouldThrowUserNotInTeachersSchoolException() {
        School otherSchool = new School();
        otherSchool.setSchoolId(UUID.randomUUID());
        otherSchool.setSchoolName("Annen skole");
        User outsideTeacher = makeUserInSchool("teacher3", SystemRole.TEACHER, otherSchool);

        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(userRepository.findByUsername("teacher3")).thenReturn(Optional.of(outsideTeacher));

        assertThrows(UserNotInTeachersSchoolException.class,
                () -> classroomService.addTeacher(CLASSROOM_ID, new AddUserRequest("teacher3"), teacher));
    }

    // -- leaveClassroom --------------------------------------------------------

    @Test
    void leaveClassroom_withMultipleTeachers_shouldRemoveTeacher() {
        classroom.getTeachers().add(coTeacher);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));
        when(classroomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        classroomService.leaveClassroom(CLASSROOM_ID, teacher);

        assertFalse(classroom.getTeachers().stream()
                .anyMatch(t -> t.getUsername().equals("teacher1")));
    }

    @Test
    void leaveClassroom_asLastTeacher_shouldThrowLastTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(LastTeacherException.class,
                () -> classroomService.leaveClassroom(CLASSROOM_ID, teacher));
    }

    @Test
    void leaveClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.leaveClassroom(CLASSROOM_ID, coTeacher));
    }

    // -- deleteClassroom -------------------------------------------------------

    @Test
    void deleteClassroom_shouldCallRepositoryDelete() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        classroomService.deleteClassroom(CLASSROOM_ID, teacher);

        verify(classroomRepository, times(1)).delete(classroom);
    }

    @Test
    void deleteClassroom_byNonTeacher_shouldThrowNotAClassroomTeacherException() {
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(Optional.of(classroom));

        assertThrows(NotAClassroomTeacherException.class,
                () -> classroomService.deleteClassroom(CLASSROOM_ID, coTeacher));
    }

    @Test
    void deleteClassroom_withUnknownId_shouldThrowClassroomNotFoundException() {
        when(classroomRepository.findById(UNKNOWN_CLASSROOM_ID)).thenReturn(Optional.empty());

        assertThrows(ClassroomNotFoundException.class,
                () -> classroomService.deleteClassroom(UNKNOWN_CLASSROOM_ID, teacher));
    }

    // -- Helpers ---------------------------------------------------------------

    /**
     * Creates a user in the shared {@code school} fixture (same school as the teacher).
     */
    private User makeUser(String username, SystemRole role) {
        return makeUserInSchool(username, role, school);
    }

    /**
     * Creates a user belonging to the given school.
     */
    private User makeUserInSchool(String username, SystemRole role, School userSchool) {
        User u = new User();
        u.setRole(role);
        u.setSchool(userSchool);
        try {
            var f = User.class.getDeclaredField("username");
            f.setAccessible(true);
            f.set(u, username);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return u;
    }

    private void setId(Classroom c, UUID id) {
        try {
            var f = Classroom.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(c, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
