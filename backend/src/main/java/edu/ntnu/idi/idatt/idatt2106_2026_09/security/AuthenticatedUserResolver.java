package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Resolves authenticated users from Spring Security authentication objects.
 */
@Component
public class AuthenticatedUserResolver {

    /**
     * Extracts the authenticated user principal from the authentication object.
     *
     * @param authentication current authentication
     * @return authenticated user
     */
    public User resolve(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new AuthenticationCredentialsNotFoundException(
                    "authentication must contain an authenticated user"
            );
        }

        if (user.getOrganization() == null || user.getOrganization().getId() == null) {
            throw new AccessDeniedException("authenticated user must belong to an organization");
        }

        return user;
    }
}
