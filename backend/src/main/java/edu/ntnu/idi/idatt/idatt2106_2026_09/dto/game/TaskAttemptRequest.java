package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.game;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for submitting a task attempt.
 *
 * @param stopPointIndex zero-based index of the stop point being attempted
 * @param taskNumber     one-based task number within the stop point
 * @param correct        whether the student's answer was correct
 * @param feedbackKey    identifier for the specific wrong answer chosen,
 *                       used to look up a tailored error explanation
 */
@Schema(description = "Payload for submitting a student's answer to a task.")
public record TaskAttemptRequest(

        @NotNull(message = "stopPointIndex must not be null")
        @Min(value = 0, message = "stopPointIndex must be 0 or greater")
        @Schema(description = "Zero-based index of the stop point.", example = "0")
        Integer stopPointIndex,

        @NotNull(message = "taskNumber must not be null")
        @Min(value = 1, message = "taskNumber must be 1 or greater")
        @Schema(description = "One-based task number within the stop point.", example = "2")
        Integer taskNumber,

        @NotNull(message = "correct must not be null")
        @Schema(description = "Whether the student answered correctly.", example = "false")
        Boolean correct,

        @Schema(description = "Optional key identifying the wrong answer chosen, used to return a tailored explanation.", example = "CLICKED_SUSPICIOUS_LINK")
        String feedbackKey
) {}
