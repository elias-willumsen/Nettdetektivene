package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.auth.AuthAuditEvent;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.AuthAuditEventType;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.auth.AuthAuditEventRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Persistence tests for {@link PersistentAuthAuditService}.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PersistentAuthAuditService.class)
class PersistentAuthAuditServiceTest {

    @Autowired
    private AuthAuditService authAuditService;

    @Autowired
    private AuthAuditEventRepository authAuditEventRepository;

    @Autowired
    private UserRepository userRepository;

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
        authAuditService.logLoginFailure("oscar");

        AuthAuditEvent event = authAuditEventRepository.findAll().getFirst();
        assertThat(event.getEventType()).isEqualTo(AuthAuditEventType.LOGIN_FAILURE);
        assertThat(event.getUsername()).isNull();
    }

    /**
     * Save a mocked user
     * @return saved user fixture
     */
    private User saveUser() {
        User user = new User();
        ReflectionTestUtils.setField(user, "username", "testOscar");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setActive(true);
        user.setPasswordHash("hash");
        user.setRole(SystemRole.PUPIL);
        return userRepository.saveAndFlush(user);
    }
}
