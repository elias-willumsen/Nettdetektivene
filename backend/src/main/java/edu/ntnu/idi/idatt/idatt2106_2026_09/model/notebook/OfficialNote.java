package edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity for a official_notes table.
 * 
 * These are premade notes created by the system and connected to a level.
 */
@Entity
@Table(name = "official_notes")
public class OfficialNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "level_id", nullable = false)
    private Integer levelId;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public OfficialNote() {

    }
    public Integer getId() { 
        return id; 
    }
    public Integer getLevelId() { 
        return levelId; 
    }
    public void setLevelId(Integer levelId) {
        this.levelId = levelId;
    }
    public String getTitle() { 
        return title; 
    }
    public void settitle(String title) {
        this.title = title;
    }
    public String getContent() { 
        return content; 
    }
    public void setContent(String content) {
        this.content = content;
    }
    public Integer getSortOrder() { 
        return sortOrder; 
    }
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }


}
