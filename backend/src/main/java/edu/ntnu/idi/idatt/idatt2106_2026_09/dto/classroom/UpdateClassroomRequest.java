package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for editing classroom information.
 *
 * @param title       updated classroom title
 * @param description updated optional description
 */
@Schema(description = "Payload for updating classroom title and description.")
public record UpdateClassroomRequest(

        @NotBlank(message = "title must not be blank")
        @Size(max = 100, message = "title must not exceed 100 characters")
        @Schema(description = "Updated classroom title.", example = "Klasse 4b")
        String title,

        @Size(max = 500, message = "description must not exceed 500 characters")
        @Schema(description = "Updated classroom description.", example = "Fjordskolen, høstterm 2026")
        String description
) {}
