package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response DTO for official notes that a student has unlocked.
 */
@Schema(description = "Response payload returned after successfully created a official note for users after each stopping points.")
public record OfficialNoteResponse(

        @Schema(description = "Identifier of the note.", example = "PSTKNTR123-01")
        UUID id,

        @Schema(description = "Identifier of the level.", example = "POST-001")
        UUID taskProgress,

        @Schema(description = "Identifier of the stopping point.", example = "PSTKNTR")
        UUID stopPoint,

        @Schema(description = "Title of the stopping point.", example = "Postkontor")
        String stopTitle,

        @Schema(description = "Title of the note.", example = "Postkontor steg 1")
        String title,

        @Schema(description = "Content of the note.", example = "Husk å sjekke hvem senderen er.")
        String content
) {

}
