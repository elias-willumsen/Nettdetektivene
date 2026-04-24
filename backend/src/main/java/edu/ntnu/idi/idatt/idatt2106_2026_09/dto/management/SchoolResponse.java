package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/**
 * Represents school data returned after successful school
 * creation or lookup.
 *
 * @param schoolId identifier of the school
 * @param schoolName name of the school
 * @param teacherUsername identifier of the bootstrap administrator user
 */
@Schema(description = "Response payload representing school data.")
public record SchoolResponse(
        @Schema(description = "Identifier of the school.", example = "9c858901-8a57-4791-81fe-4c455b099bc9")
        UUID schoolId,

        @Schema(description = "Name of the school.", example = "Oslo Handelsgymnassium")
        String schoolName,

        @Schema(description = "Identifier of the bootstrap teacher user.", example = "okmartin")
        String teacherUsername
) {
}
