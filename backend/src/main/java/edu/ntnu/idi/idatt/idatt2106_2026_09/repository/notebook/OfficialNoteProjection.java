package edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook;

import org.springframework.stereotype.Repository;

/**
 * Projection for joined official notebook data.
 * This is used to fetch official note, related level and related stop in one query.
 */
@Repository
public interface OfficialNoteProjection {
    Integer getId();
    Integer getLevelId();
    Integer getStopId();
    String getStopTitle();
    String getTitle();
    String getContent();
}
