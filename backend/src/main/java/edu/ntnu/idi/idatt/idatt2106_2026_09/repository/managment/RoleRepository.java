package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;


import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Transitional legacy role repository retained for migration and test fixture support.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role,String> {
}
