package edu.ntnu.idi.idatt.idatt2106_2026_09.service.classroom;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.*;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.*;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom.ClassroomRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service responsible for all classroom management operations.
 *
 * <p>All mutating operations validate that the acting user is a teacher in the
 * target classroom before proceeding. The last-teacher-cannot-leave rule is
 * enforced here rather than in the controller so it is impossible to bypass
 * via any code path.</p>
 */
@Service
@RequiredArgsConstructor
public class ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final UserRepository userRepository;

    // -- Create ----------------------------------------------------------------

    /**
     * Creates a new classroom with the requesting teacher as the sole initial teacher.
     *
     * @param request classroom creation payload
     * @param teacher the authenticated teacher creating the classroom
     * @return the created classroom as a response DTO
     */
    @Transactional
    public ClassroomResponse createClassroom(CreateClassroomRequest request, User teacher) {
        Classroom classroom = new Classroom();
        classroom.setTitle(request.title());
        classroom.setDescription(request.description());
        classroom.getTeachers().add(teacher);
        return toResponse(classroomRepository.save(classroom));
    }

    // -- Read ------------------------------------------------------------------

    /**
     * Returns all classrooms where the given teacher is a member.
     *
     * @param teacher the authenticated teacher
     * @return list of classrooms managed by this teacher
     */
    @Transactional(readOnly = true)
    public List<ClassroomResponse> getClassroomsForTeacher(User teacher) {
        return classroomRepository
                .findAllByTeacherUsername(teacher.getUsername())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single classroom by ID, verifying the requester is a teacher.
     *
     * @param classroomId the classroom ID
     * @param teacher     the authenticated teacher
     * @return the classroom as a response DTO
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the teacher is not in this classroom
     */
    @Transactional(readOnly = true)
    public ClassroomResponse getClassroom(UUID classroomId, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        return toResponse(classroom);
    }

    /**
     * Returns all pupils in the classroom, verifying the requester is a teacher.
     *
     * @param classroomId the classroom ID
     * @param teacher     the authenticated teacher
     * @return list of pupils in the classroom
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the teacher is not in this classroom
     */
    @Transactional(readOnly = true)
    public List<User> getPupils(UUID classroomId, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        return classroom.getPupils().stream()
                .sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername()))
                .toList();
    }

    /**
     * Returns all teachers in the classroom, verifying the requester is a teacher.
     *
     * @param classroomId the classroom ID
     * @param teacher     the authenticated teacher
     * @return list of teachers in the classroom
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the teacher is not in this classroom
     */
    @Transactional(readOnly = true)
    public List<User> getTeachers(UUID classroomId, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        return classroom.getTeachers().stream()
                .sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername()))
                .toList();
    }

    // -- Update classroom info -------------------------------------------------

    /**
     * Updates the title and description of a classroom.
     *
     * @param classroomId the classroom to update
     * @param request     payload with new title and description
     * @param teacher     the authenticated teacher performing the update
     * @return the updated classroom as a response DTO
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the teacher is not in this classroom
     */
    @Transactional
    public ClassroomResponse updateClassroom(UUID classroomId, UpdateClassroomRequest request, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        classroom.setTitle(request.title());
        classroom.setDescription(request.description());
        return toResponse(classroomRepository.save(classroom));
    }

    // -- Pupils ----------------------------------------------------------------

    /**
     * Adds a pupil to the classroom by username. Pupils cannot join by themselves —
     * they must be added explicitly by a teacher.
     *
     * @param classroomId the classroom to add the pupil to
     * @param request     payload containing the pupil's username
     * @param teacher     the authenticated teacher performing the action
     * @return the updated classroom as a response DTO
     * @throws ClassroomNotFoundException            if the classroom does not exist
     * @throws NotAClassroomTeacherException          if the actor is not a teacher in this classroom
     * @throws UserNotFoundException                  if no user exists with the given username
     * @throws UserIsTeacherException                 if the target user has the TEACHER role
     * @throws UserNotInTeachersSchoolException       if the target user is not in the teacher's school
     * @throws UserAlreadyInClassroomException        if the pupil is already enrolled
     */
    @Transactional
    public ClassroomResponse addPupil(UUID classroomId, AddUserRequest request, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);

        User pupil = requireUser(request.username());
        if (pupil.getRole() == SystemRole.TEACHER) {
            throw new UserIsTeacherException(pupil.getUsername());
        }
        if (!pupil.getSchool().getSchoolId().equals(teacher.getSchool().getSchoolId())) {
            throw new UserNotInTeachersSchoolException(
                    pupil.getUsername(), teacher.getSchool().getSchoolName());
        }
        if (classroom.getPupils().stream()
                .anyMatch(s -> s.getUsername().equals(pupil.getUsername()))) {
            throw new UserAlreadyInClassroomException(pupil.getUsername(), classroomId);
        }
        classroom.getPupils().add(pupil);
        return toResponse(classroomRepository.save(classroom));
    }

    /**
     * Removes a pupil from the classroom.
     *
     * @param classroomId the classroom to remove the pupil from
     * @param username    the username of the pupil to remove
     * @param teacher     the authenticated teacher performing the action
     * @return the updated classroom as a response DTO
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the actor is not a teacher in this classroom
     */
    @Transactional
    public ClassroomResponse removePupil(UUID classroomId, String username, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        classroom.getPupils().removeIf(s -> s.getUsername().equals(username));
        return toResponse(classroomRepository.save(classroom));
    }

    // -- Co-teachers -----------------------------------------------------------

    /**
     * Adds a co-teacher to the classroom by username.
     *
     * @param classroomId the classroom to add the co-teacher to
     * @param request     payload containing the co-teacher's username
     * @param teacher     the authenticated teacher performing the action
     * @return the updated classroom as a response DTO
     * @throws ClassroomNotFoundException            if the classroom does not exist
     * @throws NotAClassroomTeacherException          if the actor is not a teacher in this classroom
     * @throws UserNotFoundException                  if no user exists with the given username
     * @throws UserIsNotATeacherException             if the target user does not have the TEACHER role
     * @throws UserNotInTeachersSchoolException       if the target user is not in the teacher's school
     * @throws UserAlreadyInClassroomException        if the co-teacher is already in the classroom
     */
    @Transactional
    public ClassroomResponse addTeacher(UUID classroomId, AddUserRequest request, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);

        User newTeacher = requireUser(request.username());
        if (newTeacher.getRole() != SystemRole.TEACHER) {
            throw new UserIsNotATeacherException(newTeacher.getUsername());
        }
        if (!newTeacher.getSchool().getSchoolId().equals(teacher.getSchool().getSchoolId())) {
            throw new UserNotInTeachersSchoolException(
                    newTeacher.getUsername(), teacher.getSchool().getSchoolName());
        }
        if (classroom.getTeachers().stream()
                .anyMatch(t -> t.getUsername().equals(newTeacher.getUsername()))) {
            throw new UserAlreadyInClassroomException(newTeacher.getUsername(), classroomId);
        }
        classroom.getTeachers().add(newTeacher);
        return toResponse(classroomRepository.save(classroom));
    }

    // -- Leave / Delete --------------------------------------------------------

    /**
     * Removes the requesting teacher from the classroom.
     * The last teacher may not leave — they must delete the classroom or add another teacher first.
     *
     * @param classroomId the classroom to leave
     * @param teacher     the authenticated teacher wishing to leave
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the actor is not a teacher in this classroom
     * @throws LastTeacherException          if the actor is the only remaining teacher
     */
    @Transactional
    public void leaveClassroom(UUID classroomId, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);

        if (classroom.getTeachers().size() <= 1) {
            throw new LastTeacherException(classroomId);
        }
        classroom.getTeachers().removeIf(t -> t.getUsername().equals(teacher.getUsername()));
        classroomRepository.save(classroom);
    }

    /**
     * Permanently deletes the classroom and all its membership records.
     *
     * @param classroomId the classroom to delete
     * @param teacher     the authenticated teacher requesting deletion
     * @throws ClassroomNotFoundException   if the classroom does not exist
     * @throws NotAClassroomTeacherException if the actor is not a teacher in this classroom
     */
    @Transactional
    public void deleteClassroom(UUID classroomId, User teacher) {
        Classroom classroom = requireClassroom(classroomId);
        requireTeacher(classroom, teacher);
        classroomRepository.delete(classroom);
    }

    // -- Private helpers -------------------------------------------------------

    /**
     * Loads a classroom by ID or throws {@link ClassroomNotFoundException}.
     */
    private Classroom requireClassroom(UUID classroomId) {
        return classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));
    }

    /**
     * Verifies that the given user is a teacher in the classroom
     * or throws {@link NotAClassroomTeacherException}.
     */
    private void requireTeacher(Classroom classroom, User teacher) {
        boolean isTeacher = classroom.getTeachers().stream()
                .anyMatch(t -> t.getUsername().equals(teacher.getUsername()));
        if (!isTeacher) {
            throw new NotAClassroomTeacherException(teacher.getUsername(), classroom.getId());
        }
    }

    /**
     * Loads a user by username or throws {@link UserNotFoundException}.
     */
    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    /**
     * Maps a {@link Classroom} entity to a {@link ClassroomResponse} DTO.
     */
    private ClassroomResponse toResponse(Classroom classroom) {
        return new ClassroomResponse(
                classroom.getId(),
                classroom.getTitle(),
                classroom.getDescription(),
                classroom.getTeachers().stream()
                        .map(User::getUsername)
                        .collect(Collectors.toSet()),
                classroom.getPupils().stream()
                        .map(User::getUsername)
                        .collect(Collectors.toSet()),
                classroom.getCreatedAt(),
                classroom.getUpdatedAt()
        );
    }
}
