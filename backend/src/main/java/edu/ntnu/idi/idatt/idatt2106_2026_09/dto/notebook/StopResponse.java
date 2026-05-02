package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response DTO representing an unlocked stop point available in the pupil's notebook.
 */
@Schema(description = "An unlocked stop point available in the notebook.")
public record StopResponse(
        @Schema(description = "Stop point progress ID") UUID id,
        @Schema(description = "Stop name", example = "Nyhetskvartalet") String name
) {}
