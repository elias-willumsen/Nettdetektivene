package edu.ntnu.idi.idatt.idatt2106_2026_09.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.common.ApiErrorResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidCredentialsException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.InvalidRefreshTokenException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.TooManyLoginAttemptsException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.ClassroomNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.LastTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.NotAClassroomTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserAlreadyInClassroomException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserIsNotATeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserIsTeacherException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.UserNotInTeachersSchoolException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.GameSessionNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.StopPointLockedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskAlreadyCompletedException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.game.TaskLockedException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Global exception handler that converts application and security exceptions
 * into standardized API error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles malformed or incomplete authentication requests.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(AuthenticationRequestException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationRequestException(
            AuthenticationRequestException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles invalid login credentials.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized unauthorized response
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidCredentialsException(
            InvalidCredentialsException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, exception, request);
    }

    /**
     * Handles invalid refresh token failures.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized unauthorized response
     */
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRefreshTokenException(
            InvalidRefreshTokenException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, exception, request);
    }

    /**
     * Handles login rate limiting failures.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized too-many-requests response
     */
    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ApiErrorResponse> handleTooManyLoginAttemptsException(
            TooManyLoginAttemptsException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.TOO_MANY_REQUESTS, exception, request);
    }

    // -- Game exceptions ------------------------------------------------------

    /**
     * Handles a missing game session.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized 404 not-found response
     */
    @ExceptionHandler(GameSessionNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleGameSessionNotFoundException(
            GameSessionNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception, request);
    }

    /**
     * Handles an attempt to access a locked stop point.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized 409 conflict response
     */
    @ExceptionHandler(StopPointLockedException.class)
    public ResponseEntity<ApiErrorResponse> handleStopPointLockedException(
            StopPointLockedException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, exception, request);
    }

    /**
     * Handles an attempt to access a locked task.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized 409 conflict response
     */
    @ExceptionHandler(TaskLockedException.class)
    public ResponseEntity<ApiErrorResponse> handleTaskLockedException(
            TaskLockedException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, exception, request);
    }

    /**
     * Handles an attempt to complete an already-completed task.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized 409 conflict response
     */
    @ExceptionHandler(TaskAlreadyCompletedException.class)
    public ResponseEntity<ApiErrorResponse> handleTaskAlreadyCompletedException(
            TaskAlreadyCompletedException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, exception, request);
    }

        // -- Classroom exceptions -------------------------------------------------

    /**
     * Handles a missing classroom (404 Not Found).
     */
    @ExceptionHandler(ClassroomNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleClassroomNotFoundException(
            ClassroomNotFoundException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception, request);
    }

    /**
     * Handles a missing user by username (404 Not Found).
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserNotFoundException(
            UserNotFoundException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception, request);
    }

    /**
     * Handles an unauthorised classroom operation (403 Forbidden).
     */
    @ExceptionHandler(NotAClassroomTeacherException.class)
    public ResponseEntity<ApiErrorResponse> handleNotAClassroomTeacherException(
            NotAClassroomTeacherException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, exception, request);
    }

    /**
     * Handles an attempt by the last teacher to leave a classroom (409 Conflict).
     */
    @ExceptionHandler(LastTeacherException.class)
    public ResponseEntity<ApiErrorResponse> handleLastTeacherException(
            LastTeacherException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, exception, request);
    }

    /**
     * Handles duplicate membership in a classroom (409 Conflict).
     */
    @ExceptionHandler(UserAlreadyInClassroomException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAlreadyInClassroomException(
            UserAlreadyInClassroomException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, exception, request);
    }

    /**
     * Handles an attempt to add a TEACHER-role user as a pupil (400 Bad Request).
     */
    @ExceptionHandler(UserIsTeacherException.class)
    public ResponseEntity<ApiErrorResponse> handleUserIsTeacherException(
            UserIsTeacherException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles an attempt to add a non-TEACHER user as a co-teacher (400 Bad Request).
     */
    @ExceptionHandler(UserIsNotATeacherException.class)
    public ResponseEntity<ApiErrorResponse> handleUserIsNotATeacherException(
            UserIsNotATeacherException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles an attempt to add a user from a different school (400 Bad Request).
     */
    @ExceptionHandler(UserNotInTeachersSchoolException.class)
    public ResponseEntity<ApiErrorResponse> handleUserNotInTeachersSchoolException(
            UserNotInTeachersSchoolException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles invalid client input or illegal arguments.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles bean-validation failures on request bodies and parameters.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> fieldError.getField() + " " + fieldError.getDefaultMessage())
                .orElse("Request validation failed");
        return buildErrorResponse(HttpStatus.BAD_REQUEST, new IllegalArgumentException(message), request);
    }

    /**
     * Handles authorization failures.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized forbidden response
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, exception, request);
    }

    /**
     * Handles missing or invalid authentication context failures.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized unauthorized response
     */
    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationCredentialsNotFoundException(
            AuthenticationCredentialsNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, exception, request);
    }

    /**
     * Handles missing required request parameters.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles request parameter and path-variable type conversion failures,
     * such as invalid enum values.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Handles malformed JSON payloads and enum deserialization failures.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized bad-request response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                new IllegalArgumentException("Request body contains invalid values"),
                request
        );
    }

    /**
     * Handles all response status exception as not-found errors
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardised not-found request response
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatusException(
            ResponseStatusException exception,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                exception.getReason() != null ? exception.getReason() : exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(response);
    }

    /**
     * Handles all uncaught exceptions as internal server errors.
     *
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized internal-server-error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, exception, request);
    }

    /**
     * Builds a standardized API error response for the given exception and status.
     *
     * @param status HTTP status to return
     * @param exception thrown exception
     * @param request current HTTP request
     * @return standardized API error response
     */
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            Exception exception,
            HttpServletRequest request
    ) {
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
