package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a school.
 */
@Entity
@Table(name = "schools")
@Getter
@Setter
@NoArgsConstructor
public class School {

    /** The identifier of the school */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    /** The name of the school */
    @NotBlank
    @Size(max = 100)
    @Column(name = "school_name", nullable = false, unique = true, length = 100)
    private String schoolName;

    /** Timestamp of the creation */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Users belong to a school */
    @ManyToMany(mappedBy = "schools")
    private Set<User> users = new LinkedHashSet<>();

    /** Initializes creation timestamp before first persist. */
    @PrePersist
    private void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}