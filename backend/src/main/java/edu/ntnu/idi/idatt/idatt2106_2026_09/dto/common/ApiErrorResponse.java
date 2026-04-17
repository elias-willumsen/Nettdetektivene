package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Represents a standardized API error response returned by the global
 * exception handling layer.
 *
 * @param timestamp time when the error response was created
 * @param status HTTP status code
 * @param error HTTP reason phrase
 * @param message detailed error message
 * @param path request path that triggered the error
 */
@Schema(description = "Standardized API error response payload.")
public record ApiErrorResponse(
        @Schema(description = "Timestamp for when the error response was created.", example = "2026-04-03T19:30:00")
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code returned by the API.", example = "400")
        int status,

        @Schema(description = "HTTP reason phrase returned by the API.", example = "Bad Request")
        String error,

        @Schema(description = "Detailed error message explaining what went wrong.", example = "temperatureUnitTypeId must not be null")
        String message,

        @Schema(description = "Request path that triggered the error.", example = "/temperature-units")
        String path
) {
}
