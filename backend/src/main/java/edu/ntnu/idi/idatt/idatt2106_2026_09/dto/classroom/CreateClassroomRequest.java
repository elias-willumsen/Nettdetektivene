package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a new classroom.
 *
 * @param title       human-readable classroom title
 * @param description optional classroom description
 */
@Schema(description = "Payload for creating a new classroom.")
public record CreateClassroomRequest(

        @NotBlank(message = "title must not be blank")
        @Size(max = 100, message = "title must not exceed 100 characters")
        @Schema(description = "Human-readable classroom title.", example = "Klasse 3b")
        String title,

        @Size(max = 500, message = "description must not exceed 500 characters")
        @Schema(description = "Optional classroom description.", example = "Fjordskolen, vårterm 2026")
        String description
) {}
