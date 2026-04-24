package edu.ntnu.idi.idatt.idatt2106_2026_09.model.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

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
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "school_id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID schoolId;

    /** The name of the school */
    @NotBlank
    @Size(max = ValidationConstants.GEN_NAME_MAX)
    @Column(name = "school_name", nullable = false, unique = true, length = 100)
    private String schoolName;

    /** Timestamp of the creation */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp for the most recent update to the school record. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Users belong to a school */
    @ManyToMany(mappedBy = "schools")
    private Set<User> users = new LinkedHashSet<>();

    /**
     * Creates a school with the provided name.
     *
     * @param schoolName school name
     */
    public School(String schoolName) {
        this.schoolName = schoolName;
    }

    /** Initializes creation timestamp before first persist. */
    @PrePersist
    private void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    /** Refreshes the update timestamp before the entity is modified. */
    @PreUpdate
    protected void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
