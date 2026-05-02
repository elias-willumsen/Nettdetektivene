package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link Classroom} persistence operations.
 */
@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, UUID> {

    /**
     * Returns all classrooms where the given user is a teacher.
     *
     * @param username the teacher's username
     * @return classrooms managed by this teacher
     */
    @Query("SELECT c FROM Classroom c JOIN c.teachers t WHERE t.username = :username")
    List<Classroom> findAllByTeacherUsername(@Param("username") String username);

    /**
     * Returns all classrooms where the given user is a pupil.
     *
     * @param username the pupil's username
     * @return classrooms the pupil is enrolled in
     */
    @Query("SELECT c FROM Classroom c JOIN c.pupils s WHERE s.username = :username")
    List<Classroom> findAllByPupilUsername(@Param("username") String username);

    /**
     * Return all classrooms ordered by title.
     * 
     * @return all classrooms
     */
    List<Classroom> findAllByOrderByTitleAsc();

}
