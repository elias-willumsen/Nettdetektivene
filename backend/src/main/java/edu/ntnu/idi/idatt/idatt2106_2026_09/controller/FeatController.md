Example template for Controller class

```
/**
* REST controller exposing etc. . .
*/
@Tag(name = "Feat", description = " . . . ")
@RestController
@RequestMapping("/path")
@RequiredArgsConstructor
  public class FeatController {

  /**
    * Feature description
    *
    * @param request feat request payload
    * @return type of response
    */
    @Operation(
      summary = "Summary of the method",
      description = "Description of the method."
      )
    @ApiResponses({
      @ApiResponse(responseCode = "200", description = "response description"),
      @ApiResponse(responseCode = "400", description = "response description", content = @Content),
      @ApiResponse(responseCode = "401", description = "response description", content = @Content)
      })
    @PostMapping("/subpath")
    public ResponseEntity<FeatResponse> FeatFunction(
    @Valid @RequestBody FeatRequest request
      ) throws NoSuchAlgorithmException {
          .
          .
          .
      }
   }
```
