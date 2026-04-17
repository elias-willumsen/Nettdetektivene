Example of a Service class

```
/**
 * Service responsible for etc. workflows.
 * Handles etc. . .
 */
@Service
@RequiredArgsConstructor
public class FeatService {
    .
    .
    .

    /**
     * Description of the method.
     *
     * @param request 
     * @return response 
     * @throws NoSuchAlgorithmException if algorithm fails
     */
    public FeatResponse feat(FeatRequest request) throws NoSuchAlgorithmException {
        .
        .
        .
    }
}

```