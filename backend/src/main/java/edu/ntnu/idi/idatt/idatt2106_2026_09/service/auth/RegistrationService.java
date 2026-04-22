package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles account registration against JPA entities.
 */
@Service
@RequiredArgsConstructor
public class RegistrationService {

    static final String SUCCESS_MESSAGE =
            "Kontoen er registrert. Du kan nå logge inn med Feide mock innloggingsskjema.";

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registers a new user, creates missing schools if necessary, and links the user to all provided schools.
     *
     * @param request registration payload
     * @return success response message
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        String username = normalizeRequired(request.username(), "username", 31);
        String password = requirePassword(request.password());
        String firstName = normalizeRequired(request.firstName(), "firstName", 130);
        String lastName = normalizeRequired(request.lastName(), "lastName", 130);
        Set<String> schoolNames = parseSchools(request.schools());
        SystemRole role = request.role();

        if (role == null) {
            throw new AuthenticationRequestException("role must not be null");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brukernavnet er allerede i bruk");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        Set<School> resolvedSchools = resolveSchools(schoolNames);
        user.setSchool(resolvedSchools.iterator().next());
        user.setSchools(resolvedSchools);

        userRepository.save(user);

        return new RegisterResponse(SUCCESS_MESSAGE);
    }

    private Set<School> resolveSchools(Set<String> schoolNames) {
        Set<School> schools = new LinkedHashSet<>();

        for (String schoolName : schoolNames) {
            School school = schoolRepository.findBySchoolName(schoolName)
                    .orElseGet(() -> {
                        School newSchool = new School();
                        newSchool.setSchoolName(schoolName);
                        return schoolRepository.save(newSchool);
                    });
            schools.add(school);
        }

        return schools;
    }

    private String requirePassword(String value) {
        if (value == null || value.isBlank()) {
            throw new AuthenticationRequestException("password must not be blank");
        }

        if (value.length() > 255) {
            throw new AuthenticationRequestException("password is too long");
        }

        return value;
    }

    private Set<String> parseSchools(String schoolsValue) {
        if (schoolsValue == null) {
            throw new AuthenticationRequestException("schools must not be blank");
        }

        Set<String> schoolNames = Arrays.stream(schoolsValue.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> normalizeRequired(value, "school", 100))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (schoolNames.isEmpty()) {
            throw new AuthenticationRequestException("schools must not be blank");
        }

        return schoolNames;
    }

    private String normalizeRequired(String value, String fieldName, int maxLength) {
        if (value == null) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }

        String normalizedValue = value.trim();
        if (normalizedValue.isBlank()) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }

        if (normalizedValue.length() > maxLength) {
            throw new AuthenticationRequestException(fieldName + " is too long");
        }

        return normalizedValue;
    }
}
