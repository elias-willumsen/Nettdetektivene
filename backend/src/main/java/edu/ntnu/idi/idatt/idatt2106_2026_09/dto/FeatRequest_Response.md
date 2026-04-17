Example template for DTO class

Request class:
```
/**
 * Request payload representing etc. . .
 *
 * @param param
 * @param param
 */
@Schema(description = "Description of the request payload.")
public record FeatRequest(

        @Schema(description = "Description of the first param", example = "Example of the first param")
        @NotBlank
        @Size(max = 50)
        String username,

        @Schema(description = "Description of the second param", example = "Example of the secod param")
        @NotBlank
        @Size(min = 8, max = 255)
        String password
) {
}
```
Response class:

```

/**
 * Response payload returned after etc. . .
 *
 * @param param
     .
     .
     .
 * @param param
 */
@Schema(description = "Description of the request payload.")
public record FeatResponse(
        @Schema(description = "Description of the first param.", example = "Example of the first param")
        String accessToken,
            .
            .
            .
        @Schema(description = "Description of the last param.", example = "Example of the last param")
        SystemRole role
) {
}

```
