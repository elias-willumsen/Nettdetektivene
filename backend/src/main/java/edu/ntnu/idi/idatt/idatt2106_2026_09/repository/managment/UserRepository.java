package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for user persistence operations.
 * Provides query methods used by authentication, administration,
 * and tenant-isolated user management workflows.
 */
@Repository
public interface UserRepository extends JpaRepository<User,String> {

    Optional<User> findByUsername(String username);
}
