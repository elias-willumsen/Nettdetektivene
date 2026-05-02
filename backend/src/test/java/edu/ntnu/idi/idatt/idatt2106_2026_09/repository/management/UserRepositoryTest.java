package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * Repository tests for {@link UserRepository}.
 * Verifies school-scoped user lookups and counting queries.
 */
@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Sql(scripts = "/db.migration/h2-notebook-defaults.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    /**
     * Verifies that a user can be found by school and username.
     */
    @Test
    void findBySchoolAndUsernameReturnsMatchingUser() {
        School school = saveSchool("School One");
        SystemRole teacherRole = saveRole(school, "TEACHER");
        User user = saveUser(school, "teacher", true, teacherRole);

        assertThat(userRepository.findByUsernameAndSchool(user.getUsername(), school))
                .contains(user);
    }

    /**
     * Verifies that a user is not returned when queried with a different school.
     */
    @Test
    void findByUsernameAndSchoolReturnsEmptyForDifferentSchool() {
        School organization = saveSchool("School One");
        School otherSchool = saveSchool("School Two");
        SystemRole adminRole = saveRole(organization, "TEACHER");
        User user = saveUser(organization, "teacher", true, adminRole);

        assertThat(userRepository.findByUsernameAndSchool(user.getUsername(), otherSchool))
                .isEmpty();
    }

    /**
     * Verifies that active-role counting excludes inactive users.
     */
    @Test
    void countBySchoolAndActiveTrueAndRolesNameCountsOnlyActiveMatchingUsers() {
        School school = saveSchool("School One");
        SystemRole teacherRole = saveRole(school, "TEACHER");
        saveUser(school, "active-teacher", true, teacherRole);
        saveUser(school, "inactive-teacher", false, teacherRole);

        assertThat(userRepository.countBySchoolAndActiveTrueAndRole(school, SystemRole.TEACHER))
                .isEqualTo(1);
    }

    /**
     * Persists a school with a unique name.
     *
     * @param name school name prefix
     * @return persisted school
     */
    private School saveSchool(String name) {
        School school = new School();
        school.setSchoolName(name + "-" + UUID.randomUUID());
        return schoolRepository.saveAndFlush(school);
    }

    /**
     * Persists a role in the given organization.
     *
     * @param school owning school
     * @param name role name
     * @return persisted role
     */
    private SystemRole saveRole(School school, String name) {
        return SystemRole.valueOf(name);
    }

    /**
     * Persists a user in the given organization with the supplied role.
     *
     * @param school owning school
     * @param username username
     * @param active whether the account is active
     * @param role assigned role
     * @return persisted user
     */
    private User saveUser(
            School school,
            String username,
            boolean active,
            SystemRole role
    ) {
        User user = new User();
        user.setSchool(school);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setUsername(username);
        user.setPasswordHash("hash");
        user.setActive(active);
        user.setRole(role);
        return userRepository.saveAndFlush(user);
    }
}
