package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for school persistence operations.
 */
@Repository
public interface SchoolRepository extends JpaRepository<School, UUID> {

    /**
     * Finds a school by its unique name.
     *
     * @param schoolName school name
     * @return the matching school if found
     */
    Optional<School> findBySchoolName(String schoolName);

    /**
     * Finds a school by its unique identifier.
     *
     * @param schoolId school's identifier
     * @return the matching school if found
     */
    Optional<School> findSchoolBySchoolId(UUID schoolId);

    /**
     * Checks whether a school with the given name already exists.
     *
     * @param schoolName school name
     * @return {@code true} if a matching school exists, otherwise {@code false}
     */
    boolean existsBySchoolName(
            String schoolName
    );

    /**
     * Returns all schools ordered by name.
     * @return all schools
     */
    List<School> findAllByOrderBySchoolNameAsc();
}