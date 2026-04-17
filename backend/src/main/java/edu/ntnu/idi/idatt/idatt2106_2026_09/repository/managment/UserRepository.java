package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,String> {

    //@EntityGraph(attributePaths = {"users"})
    Optional<User> findByUsername(String username);
}
