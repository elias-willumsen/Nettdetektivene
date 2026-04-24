package edu.ntnu.idi.idatt.idatt2106_2026_09.security;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Centralized authorization helper for common role and school checks.
 */
@Service("authorizationService")
public class AuthorizationService {

    /**
     * Ensures the user is active and belongs to the given school.
     *
     * @param user acting user
     * @param school school scope
     */
    public void ensureActiveUserInSchool(User user, School school) {
        validateUser(user);
        validateSchool(school);

        if (!user.isActive()) {
            throw new AccessDeniedException("Only an active user may perform this action");
        }

        if (!school.getSchoolId().equals(user.getSchool().getSchoolId())) {
            throw new AccessDeniedException("Acting user does not belong to the school");
        }
    }


    /**
     * Ensures the user is an active teacher within the given school.
     *
     * @param user acting user
     * @param school school scope
     */
    public void ensureTeacher(User user, School school) {
        ensureActiveUserInSchool(user, school);

        if (!hasAnyRole(user, SystemRole.TEACHER)) {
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

    /**
     * Helper method to validate an authenticated user
     * @param user acting user
     */
    private void validateUser(User user) {
        if (user == null || user.getUsername() == null) {
            throw new AuthenticationCredentialsNotFoundException(
                    "authentication must contain an authenticated user"
            );
        }

        if (user.getSchool() == null || user.getSchool().getSchoolId() == null) {
            throw new AccessDeniedException("authenticated user must belong to an school");
        }
    }

    /**
     * Helper method to validate a school
     * @param school the owning school
     */
    private void validateSchool(School school) {
        if (school == null || school.getSchoolId() == null) {
            throw new IllegalArgumentException("school must not be null");
        }
    }
}
