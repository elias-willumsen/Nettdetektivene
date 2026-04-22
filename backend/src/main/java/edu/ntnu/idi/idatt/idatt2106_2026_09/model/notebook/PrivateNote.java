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
 * JPA entity for a private_notes table.
 * This represents a student's own personal note/reflection for one specific stop in the game.
 */
@Entity
@Table(name = "private_notes")
@Getter
@Setter
public class PrivateNote {

    /** The identifier of the private note */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** The user identifier to which the note belongs to */
    @Column(name = "user_id", nullable = false, length = 31)
    private String userId;

    /** The identifier of the stopping point */
    @Column(name = "stop_id", nullable = false)
    private Integer stopId;

    /** The title of the note */
    @Column(nullable = false, length = 50)
    private String title;

    /** The content of the note */
    @Column(columnDefinition = "TEXT")
    private String content;

    /** The timestamp when the note was created */
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** The timestamp when the not was updated */
    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public PrivateNote() {

    }
}
