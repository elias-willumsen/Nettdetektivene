package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.classroom;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.AddUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.ClassroomResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.CreateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom.UpdateClassroomRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.common.ApiErrorResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.RequireTeacher;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.classroom.ClassroomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing classroom management endpoints for teachers.
 *
 * <p>All endpoints require a valid JWT and the TEACHER role
 * ({@link RequireTeacher}). The acting teacher is resolved from the
 * JWT principal via {@link AuthenticatedUserResolver} so teachers can
 * only manage classrooms they belong to.</p>
 *
 * <p>Endpoint overview:
 * <pre>
 *   POST   /classrooms                          – create classroom
 *   GET    /classrooms                          – list own classrooms
 *   GET    /classrooms/{id}                     – get one classroom
 *   PUT    /classrooms/{id}                     – edit title/description
 *   POST   /classrooms/{id}/students            – add student by username
 *   DELETE /classrooms/{id}/students/{username} – remove student
 *   POST   /classrooms/{id}/teachers            – add co-teacher
 *   DELETE /classrooms/{id}/leave               – leave classroom
 *   DELETE /classrooms/{id}                     – delete classroom
 * </pre>
 * </p>
 */
@Tag(name = "Classrooms", description = "Classroom management for teachers")
@RestController
@RequestMapping("/classrooms")
@RequireTeacher
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;
    private final AuthenticatedUserResolver userResolver;

    // -- Create ----------------------------------------------------------------

    @Operation(summary = "Create a classroom",
            description = "Creates a new classroom. The authenticated teacher becomes the sole initial teacher.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Classroom created"),
            @ApiResponse(responseCode = "400", description = "Invalid payload",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Teacher role required", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ClassroomResponse> createClassroom(
            @Valid @RequestBody CreateClassroomRequest request,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        ClassroomResponse response = classroomService.createClassroom(request, teacher);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -- Read ------------------------------------------------------------------

    @Operation(summary = "List own classrooms",
            description = "Returns all classrooms where the authenticated teacher is a member.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Classrooms returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Teacher role required", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ClassroomResponse>> listClassrooms(Authentication authentication) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.getClassroomsForTeacher(teacher));
    }

    @Operation(summary = "Get a classroom",
            description = "Returns a single classroom by ID. The teacher must be a member of the classroom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Classroom returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{classroomId}")
    public ResponseEntity<ClassroomResponse> getClassroom(
            @PathVariable UUID classroomId,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.getClassroom(classroomId, teacher));
    }

    // -- Update info -----------------------------------------------------------

    @Operation(summary = "Edit classroom info",
            description = "Updates the title and description of a classroom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Classroom updated"),
            @ApiResponse(responseCode = "400", description = "Invalid payload",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{classroomId}")
    public ResponseEntity<ClassroomResponse> updateClassroom(
            @PathVariable UUID classroomId,
            @Valid @RequestBody UpdateClassroomRequest request,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.updateClassroom(classroomId, request, teacher));
    }

    // -- Students --------------------------------------------------------------

    @Operation(summary = "Add student by username",
            description = "Adds a student to the classroom by username. "
                    + "Students cannot join classrooms themselves; they must be added by a teacher.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student added"),
            @ApiResponse(responseCode = "400", description = "Invalid payload or user not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom or user not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Student already in classroom",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{classroomId}/students")
    public ResponseEntity<ClassroomResponse> addStudent(
            @PathVariable UUID classroomId,
            @Valid @RequestBody AddUserRequest request,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.addStudent(classroomId, request, teacher));
    }

    @Operation(summary = "Remove (kick) a student",
            description = "Removes a student from the classroom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{classroomId}/students/{username}")
    public ResponseEntity<ClassroomResponse> removeStudent(
            @PathVariable UUID classroomId,
            @PathVariable String username,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.removeStudent(classroomId, username, teacher));
    }

    // -- Co-teachers -----------------------------------------------------------

    @Operation(summary = "Add a co-teacher",
            description = "Adds another teacher to the classroom by username. "
                    + "The target user must have the TEACHER role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Co-teacher added"),
            @ApiResponse(responseCode = "400", description = "User does not have TEACHER role",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom or user not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Co-teacher already in classroom",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{classroomId}/teachers")
    public ResponseEntity<ClassroomResponse> addTeacher(
            @PathVariable UUID classroomId,
            @Valid @RequestBody AddUserRequest request,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        return ResponseEntity.ok(classroomService.addTeacher(classroomId, request, teacher));
    }

    // -- Leave / Delete --------------------------------------------------------

    @Operation(summary = "Leave classroom",
            description = "Removes the authenticated teacher from the classroom. "
                    + "The last remaining teacher may not leave — add another teacher first or delete the classroom.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Left classroom successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Cannot leave — last teacher in classroom",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{classroomId}/leave")
    public ResponseEntity<Void> leaveClassroom(
            @PathVariable UUID classroomId,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        classroomService.leaveClassroom(classroomId, teacher);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete classroom",
            description = "Permanently deletes the classroom and all its membership records.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Classroom deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Not a teacher in this classroom", content = @Content),
            @ApiResponse(responseCode = "404", description = "Classroom not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{classroomId}")
    public ResponseEntity<Void> deleteClassroom(
            @PathVariable UUID classroomId,
            Authentication authentication
    ) {
        User teacher = userResolver.resolve(authentication);
        classroomService.deleteClassroom(classroomId, teacher);
        return ResponseEntity.noContent().build();
    }
}
