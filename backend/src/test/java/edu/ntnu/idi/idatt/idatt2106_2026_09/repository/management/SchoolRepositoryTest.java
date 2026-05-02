package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for {@link SchoolRepository}.
 * Verifies school lookup, existence checks, and ordered listing.
 */
@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Sql(scripts = "/db.migration/h2-notebook-defaults.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class SchoolRepositoryTest {

    @Autowired
    private SchoolRepository schoolRepository;

    /**
     * Verifies that a school can be loaded by its unique name.
     */
    @Test
    void findByNameReturnsMatchingOrganization() {
        School school = new School();
        school.setSchoolName("Beta School");
        school = schoolRepository.saveAndFlush(school);

        assertThat(schoolRepository.findBySchoolName("Beta School"))
                .contains(school);
    }

    /**
     * Verifies that existence checks return false for missing school.
     */
    @Test
    void existsByNameReturnsFalseWhenSchoolDoesNotExist() {
        assertThat(schoolRepository.existsBySchoolName("Missing School"))
                .isFalse();
    }

    /**
     * Verifies that schools are returned in ascending name order.
     */
    @Test
    void findAllByOrderByNameAscReturnsOrganizationsSortedByName() {
        schoolRepository.deleteAll();
        School zeta = new School();
        zeta.setSchoolName("Zeta School");
        School alpha = new School();
        alpha.setSchoolName("Alpha School");
        schoolRepository.saveAllAndFlush(List.of(zeta, alpha));

        assertThat(schoolRepository.findAllByOrderBySchoolNameAsc()
                .stream()
                .map(School::getSchoolName)
                .toList())
                .containsSequence("Alpha School", "Zeta School");
    }
}
