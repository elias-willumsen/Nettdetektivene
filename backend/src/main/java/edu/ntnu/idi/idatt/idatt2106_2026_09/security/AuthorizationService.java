package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.Organization;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Centralized authorization helper for common role and organization checks.
 */
@Service("authorizationService")
public class AuthorizationService {

    /**
     * Ensures the user is active and belongs to the given organization.
     *
     * @param user acting user
     * @param organization organization scope
     */
    public void ensureActiveUserInOrganization(User user, Organization organization) {
        validateUser(user);
        validateOrganization(organization);

        if (!user.isActive()) {
            throw new AccessDeniedException("Only an active user may perform this action");
        }

        if (!organization.getId().equals(user.getOrganization().getId())) {
            throw new AccessDeniedException("Acting user does not belong to the organization");
        }
    }

    /**
     * Ensures the user is an active admin within the given organization.
     *
     * @param user acting user
     * @param organization organization scope
     */
    public void ensureAdmin(User user, Organization organization) {
        ensureActiveUserInOrganization(user, organization);

        if (!hasRole(user, SystemRole.ADMIN)) {
            throw new AccessDeniedException("Only an active admin may perform this action");
        }
    }

    /**
     * Ensures the user is an active manager or admin within the given organization.
     *
     * @param user acting user
     * @param organization organization scope
     */
    public void ensureManagerOrAdmin(User user, Organization organization) {
        ensureActiveUserInOrganization(user, organization);

        if (!hasAnyRole(user, SystemRole.ADMIN, SystemRole.MANAGER)) {
            throw new AccessDeniedException("Only an active admin or manager may perform this action");
        }
    }

    /**
     * Checks whether the user has the requested role.
     *
     * @param user user to inspect
     * @param role role to compare
     * @return {@code true} when the role matches
     */
    public boolean hasRole(User user, SystemRole role) {
        return user != null && user.getRole() == role;
    }

    /**
     * Checks whether the user has any of the requested roles.
     *
     * @param user user to inspect
     * @param roles candidate roles
     * @return {@code true} when one role matches
     */
    public boolean hasAnyRole(User user, SystemRole... roles) {
        if (user == null || user.getRole() == null || roles == null) {
            return false;
        }

        for (SystemRole role : roles) {
            if (user.getRole() == role) {
                return true;
            }
        }

        return false;
    }

    private void validateUser(User user) {
        if (user == null || user.getEmployeeId() == null) {
            throw new AuthenticationCredentialsNotFoundException(
                    "authentication must contain an authenticated user"
            );
        }

        if (user.getOrganization() == null || user.getOrganization().getId() == null) {
            throw new AccessDeniedException("authenticated user must belong to an organization");
        }
    }

    private void validateOrganization(Organization organization) {
        if (organization == null || organization.getId() == null) {
            throw new IllegalArgumentException("organization must not be null");
        }
    }
}
