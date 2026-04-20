package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for school persistence operations.
 */
@Repository
public interface SchoolRepository extends JpaRepository<School, Integer> {

    Optional<School> findBySchoolName(String schoolName);
}