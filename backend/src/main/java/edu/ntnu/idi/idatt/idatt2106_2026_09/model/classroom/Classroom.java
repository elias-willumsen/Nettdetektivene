package edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * JPA entity representing a classroom owned and managed by one or more teachers.
 *
 * <p>A classroom has a human-readable title and an optional description.
 * Teachers are added explicitly by an existing teacher in the room; students
 * cannot join by themselves (they are added by a teacher via username lookup).
 * At least one teacher must remain in the classroom at all times — the last
 * teacher may not leave.</p>
 */
@Entity
@Table(name = "classrooms")
@Getter
@Setter
@NoArgsConstructor
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "classroom_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** Human-readable classroom title shown to teachers and students. */
    @NotBlank
    @Size(max = 100)
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    /** Optional description giving students context about the classroom. */
    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    /** Teachers who can manage this classroom. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "classroom_teachers",
            joinColumns = @JoinColumn(name = "classroom_id"),
            inverseJoinColumns = @JoinColumn(name = "username")
    )
    private Set<User> teachers = new HashSet<>();

    /** Students enrolled in this classroom. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "classroom_students",
            joinColumns = @JoinColumn(name = "classroom_id"),
            inverseJoinColumns = @JoinColumn(name = "username")
    )
    private Set<User> students = new HashSet<>();

    /** Timestamp when this classroom was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp of the most recent update to this classroom. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
