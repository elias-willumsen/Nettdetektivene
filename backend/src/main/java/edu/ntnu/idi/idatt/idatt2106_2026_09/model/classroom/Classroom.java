package edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * JPA entity representing a classroom owned and managed by one or more teachers.
 */
@Entity
@Table(name = "classrooms")
@Getter
@Setter
@NoArgsConstructor
public class Classroom {

    /** The identifier of the classroom */
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "classroom_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /** The name of the classroom */
    @NotBlank
    @Size(max = ValidationConstants.CLASSROOM_NAME_MAX)
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    /** The description of the classroom */
    @Size(max = ValidationConstants.DESCRIPTION_MAX)
    @Column(name = "description", length = 500)
    private String description;

    /** The school the classroom belongs to */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "classroom_teachers",
            joinColumns = @JoinColumn(name = "classroom_id"),
            inverseJoinColumns = @JoinColumn(name = "username")
    )
    private Set<User> teachers = new HashSet<>();

    /** The pupils in the classroom */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "classroom_pupils",
            joinColumns = @JoinColumn(name = "classroom_id"),
            inverseJoinColumns = @JoinColumn(name = "username")
    )
    private Set<User> pupils = new HashSet<>();

    /** Timestamps for creation and update */
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the classroom record. */
    @Column(name = "updated_at", nullable = false, insertable = false)
    private LocalDateTime updatedAt;
}