package edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA entity for an official_notes table.
 * These are premade notes created by the system and connected to a level.
 */
@Entity
@Table(name = "official_notes")
@Getter
@Setter
public class OfficialNote {

    /** The identifier of the official note */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** The identifier of the game level */
    @Column(name = "level_id", nullable = false)
    private Integer levelId;

    /** The title of the note */
    @Column(nullable = false, length = 50)
    private String title;

    /** The content of the note */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** The order of the note */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    /** The timestamp the note was created */
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** The timestamp the note was updated */
    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public OfficialNote() {

    }
}
