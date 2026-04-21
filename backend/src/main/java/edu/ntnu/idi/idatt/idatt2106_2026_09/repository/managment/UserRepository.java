package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for user persistence operations.
 * Provides query methods used by authentication, administration,
 * and tenant-isolated user management workflows.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Find a user by username
     *
     * @param username acting user
     * @return username of the acting user
     */
    Optional<User> findByUsername(String username);


    /**
     * Finds a user by username within the given school.
     *
     * @param username user identifier
     * @param school owning school
     * @return the matching user if found
     */
    @EntityGraph(attributePaths = {"school"})
    Optional<User>findByUsernameAndSchool(String username, School school);

    /**
     * Returns all users that belong to the given school.
     *
     * @param school owning school
     * @return all users within the school
     */
    @EntityGraph(attributePaths = {"school"})
    List<User> findAllBySchool(School school);

    /**
     * Counts active users in a school that have a role with the given name.
     *
     * @param school owning school
     * @param role role name to count, such as TEACHER
     * @return number of active users in the school with the given role
     */
    long countBySchoolAndActiveTrueAndRole(
            School school,
            SystemRole role
    );

    /**
     * Checks whether a user with the given email already exists in the school.
     *
     * @param school owning school
     * @param username username within the school
     * @return {@code true} if a matching user exists, otherwise {@code false}
     */
    boolean existsBySchoolAndUsername(
            School school,
            String username
    );
}
