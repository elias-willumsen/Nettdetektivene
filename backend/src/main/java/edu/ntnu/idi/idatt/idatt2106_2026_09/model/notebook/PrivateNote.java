package edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity for a private_notes table.
 * 
 * This represents a student's own personal note/reflection for one specific stop in the game.
 */
@Entity
@Table(name = "private_notes")
public class PrivateNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "stop_id", nullable = false)
    private Integer stopId;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public PrivateNote() {

    }

    public Integer getId() { 
        return id; 
    }
    public Integer getUserId() { 
        return userId; 
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    public Integer getStopId() { 
        return stopId; 
    }
    public void setStopId(Integer stopId) {
        this.stopId = stopId;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

}
