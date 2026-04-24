package edu.ntnu.idi.idatt.idatt2106_2026_09.service.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.CreateSchoolRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.SchoolResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import java.util.Locale;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for school onboarding workflows.
 * Creates schools and provisions the first teachers account
 * within a single transaction.
 */
@Service
@RequiredArgsConstructor
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new school from the bootstrap request and returns
     * response data for the created school and initial teacher user.
     *
     * @param request school bootstrap request payload
     * @return response describing the created school and teacher user
     */
    @Transactional
    public SchoolResponse createSchool (CreateSchoolRequest request) {
        validateRequest(request);

        BootstrapResult bootstrapResult = bootstrapSchool(
                request.schoolName(),
                request.teacherFirstName(),
                request.teacherLastName(),
                request.teacherUsername(),
                request.teacherPassword()
        );

        return new SchoolResponse(
                bootstrapResult.school.getSchoolId(),
                bootstrapResult.school.getSchoolName(),
                bootstrapResult.teacherUser.getUsername()
        );
    }

    /**
     * Retrieves school response data for the given school identifier.
     *
     * @param schoolId school identifier to look up
     * @return response describing the requested school
     */
    @Transactional(readOnly = true)
    public SchoolResponse getSchoolById(UUID schoolId) {
        validateSchoolId(schoolId);

        School school = schoolRepository.findSchoolBySchoolId(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("School not found: " + schoolId));

        String teacherUsername = userRepository.findAllBySchool(school).stream()
                .filter(user -> user.getRole() == SystemRole.TEACHER)
                .map(User::getUsername)
                .findFirst()
                .orElse(null);

        return new SchoolResponse(
                school.getSchoolId(),
                school.getSchoolName(),
                teacherUsername
        );
    }

    /**
     * Creates a new school and provisions the first teacher user.
     *
     * @param schoolName unique school name
     * @param firstName teacher user's first name
     * @param lastName teacher user's last name
     * @param username teacher user's username
     * @param rawPassword teacher user's raw password before hashing
     * @return the created school
     * @throws IllegalArgumentException if required input is blank or the school name already exists
     */
    @Transactional
    public School createSchoolWithTeacher(
            String schoolName,
            String firstName,
            String lastName,
            String username,
            String rawPassword
    ) {
        return bootstrapSchool(
                schoolName,
                firstName,
                lastName,
                username,
                rawPassword
        ).school();
    }

    /**
     * Performs the school bootstrap workflow and returns the created
     * school together with its initial teacher.
     *
     * @param schoolName unique school name
     * @param firstName teacher user's first name
     * @param lastName teacher user's last name
     * @param username teacher user's username
     * @param rawPassword teacher user's raw password before hashing
     * @return bootstrap result containing the school and admin user
     */
    private BootstrapResult bootstrapSchool(
            String schoolName,
            String firstName,
            String lastName,
            String username,
            String rawPassword
    ) {
        validateRequiredInput("schoolName", schoolName);
        validateRequiredInput("firstName", firstName);
        validateRequiredInput("lastName", lastName);
        validateRequiredInput("username", username);
        validateRequiredInput("rawPassword", rawPassword);

        String normalizedSchoolName = schoolName.trim();
        String normalizedFirstName = firstName.trim();
        String normalizedLastName = lastName.trim();

        if (schoolRepository.existsBySchoolName(normalizedSchoolName)) {
            throw new IllegalArgumentException("School name already exists: " + normalizedSchoolName);
        }

        School school = new School();
        school.setSchoolName(normalizedSchoolName);
        school = schoolRepository.save(school);

        User user = new User();
        user.setSchool(school);
        user.setFirstName(normalizedFirstName);
        user.setLastName(normalizedLastName);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        user.setRole(SystemRole.TEACHER);
        user = userRepository.save(user);

        return new BootstrapResult(school, user);
    }

    /**
     * Validates that a required string argument contains non-blank text.
     *
     * @param fieldName name of the field being validated
     * @param value value to validate
     * @throws IllegalArgumentException if the value is null, empty, or blank
     */
    private void validateRequiredInput(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    /**
     * Validates that the school bootstrap request exists.
     *
     * @param request request to validate
     */
    private void validateRequest(CreateSchoolRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request must not be null");
        }
    }

    /**
     * Validates that a school identifier is present.
     *
     * @param schoolId school identifier to validate
     */
    private void validateSchoolId(UUID schoolId) {
        if (schoolId == null) {
            throw new IllegalArgumentException("schoolId must not be null");
        }
    }

    /**
     * Internal value object containing the created school and
     * bootstrap administrator.
     *
     * @param school created school
     * @param teacherUser created administrator user
     */
    private record BootstrapResult(
            School school,
            User teacherUser
    ) {
    }
}
