package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.AuthAuditEvent;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.AuthAuditEventRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Persistence tests for {@link PersistentAuthAuditService}.
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(PersistentAuthAuditService.class)
class PersistentAuthAuditServiceTest {

    @Autowired
    private AuthAuditService authAuditService;

    @Autowired
    private AuthAuditEventRepository authAuditEventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    /**
     * Ensures that successfully logged-in user should persist
     */
    @Test
    void logLoginSuccessShouldPersistResolvedUserContext() {
        authAuditEventRepository.deleteAll();
        User user = saveUser();

        authAuditService.logLoginSuccess(user);

        AuthAuditEvent event = authAuditEventRepository.findAll().getFirst();
        assertThat(event.getEventType()).isEqualTo(AuthAuditEventType.LOGIN_SUCCESS);
        assertThat(event.getUsername()).isEqualTo(user.getUsername());
        assertThat(event.getOccurredAt()).isNotNull();
    }

    /**
     * Ensures the unsuccessful login attempts should persist
     */
    @Test
    void logLoginFailureShouldPersistAnonymousAttemptContext() {
        authAuditEventRepository.deleteAll();
        authAuditService.logLoginFailure("okmartin");

        AuthAuditEvent event = authAuditEventRepository.findAll().getFirst();
        assertThat(event.getEventType()).isEqualTo(AuthAuditEventType.LOGIN_FAILURE);
        assertThat(event.getUsername()).isEqualTo(saveUser().getUsername());
    }

    /**
     * Save a mocked user
     * @return saved user fixture
     */
    private User saveUser() {
        School school = new School();
        school.setSchoolName("NO-" + UUID.randomUUID());
        school = schoolRepository.saveAndFlush(school);

        User user = new User();
        user.setSchool(school);
        ReflectionTestUtils.setField(user, "username", "okmartin");
        user.setFirstName("Test");
        user.setLastName("Oscar");
        user.setActive(true);
        user.setPasswordHash("hash");
        user.setRole(SystemRole.PUPIL);
        return userRepository.saveAndFlush(user);
    }
}
