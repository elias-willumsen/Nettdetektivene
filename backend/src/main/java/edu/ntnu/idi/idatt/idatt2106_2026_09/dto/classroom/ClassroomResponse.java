package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Response payload representing a classroom.
 *
 * @param id          classroom identifier
 * @param title       classroom title
 * @param description optional classroom description
 * @param teacherUsernames usernames of teachers in the classroom
 * @param studentUsernames usernames of students in the classroom
 * @param createdAt   creation timestamp
 * @param updatedAt   last update timestamp
 */
@Schema(description = "Classroom details returned by the API.")
public record ClassroomResponse(

        @Schema(description = "Classroom identifier.", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Classroom title.", example = "Klasse 3b")
        String title,

        @Schema(description = "Classroom description.", example = "Fjordskolen, vårterm 2026")
        String description,

        @Schema(description = "Usernames of teachers in this classroom.")
        Set<String> teacherUsernames,

        @Schema(description = "Usernames of students in this classroom.")
        Set<String> studentUsernames,

        @Schema(description = "Timestamp when the classroom was created.")
        LocalDateTime createdAt,

        @Schema(description = "Timestamp of the most recent update.")
        LocalDateTime updatedAt
) {}
