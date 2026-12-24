package brews.services;

import brews.domain.User;

import java.util.Set;

/**
 * Service interface for managing user-related operations.
 */
public interface UserService {

    /**
     * Retrieves the details of the currently authenticated user.
     *
     * @return The User entity representing the current user
     */
    User getCurrentUserDetails();

    /**
     * Updates the details of a specific user.
     *
     * @param username The username of the user to update
     * @param user The User entity containing updated information
     * @return The updated User entity
     */
    User updateUserDetails(String username, User user);

    /**
     * Updates the password of the currently authenticated user.
     *
     * @param oldPassword The current password
     * @param newPassword The new password
     * @return true if the password was updated successfully, false otherwise
     */
    boolean updatePassword(String oldPassword, String newPassword);

    /**
     * Registers a new user.
     *
     * @param user The User entity to register
     * @param roles The set of roles to assign to the user
     * @return The registered User entity
     */
    User registerUser(User user, Set<String> roles);
}
