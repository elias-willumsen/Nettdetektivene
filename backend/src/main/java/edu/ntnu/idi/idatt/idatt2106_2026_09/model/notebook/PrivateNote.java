package edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook;

import java.time.LocalDateTime;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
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
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** The user identifier to which the note belongs to */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "username", nullable = false)
    private User user;

    /** The identifier of the stopping point */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stop_point_progress_id", nullable = false)
    private StopPointProgress stopPointProgress;

    /** The title of the note */
    @Column(nullable = false, length = ValidationConstants.NOTE_TITLE_MAX)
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
