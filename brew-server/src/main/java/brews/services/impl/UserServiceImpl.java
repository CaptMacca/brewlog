package brews.services.impl;

import brews.domain.Role;
import brews.domain.RoleName;
import brews.domain.User;
import brews.repository.RoleRepository;
import brews.repository.UserRepository;
import brews.services.UserService;
import brews.services.exceptions.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * Implementation of the UserService interface for managing user-related operations.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_ROLE_NAME = RoleName.ROLE_ADMIN.name();
    private static final String USER_ROLE_NAME = RoleName.ROLE_USER.name();


    /**
     * Retrieves the details of the currently authenticated user.
     *
     * @return The User entity representing the current user
     * @throws UserNotAuthenticatedException if the user is not authenticated
     */
    @Override
    public User getCurrentUserDetails() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            throw new UserNotAuthenticatedException();
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        return getUser(userDetails.getUsername());
    }

    /**
     * Updates the details of a user identified by their username.
     *
     * @param username The username of the user to update
     * @param user The updated user information
     * @return The updated User entity
     */
    @Override
    public User updateUserDetails(String username, User user) {
        User existingUser = getUser(username);
        existingUser.setEmail(user.getEmail());
        existingUser.setFirstName(user.getFirstName());
        existingUser.setSurname(user.getSurname());
        return userRepository.saveAndFlush(existingUser);
    }

    /**
     * Updates the password for the currently authenticated user.
     *
     * @param oldPassword The current password
     * @param updatePassword The new password
     * @return true if the password was updated successfully
     */
    @Override
    public boolean updatePassword(String oldPassword, String updatePassword) {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            throw new UserNotAuthenticatedException();
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        String currentPassword = userDetails.getPassword();
        if (currentPassword == null) {
            throw new UserPasswordMismatchException("The current password of the user could not be found");
        }
        if (passwordEncoder.matches(oldPassword, currentPassword)) {
            String newPassword = passwordEncoder.encode(updatePassword);
            User existingUser = getUser(userDetails.getUsername());
            existingUser.setPassword(newPassword);
            userRepository.save(existingUser);
        } else {
            throw new UserPasswordMismatchException("The supplied current password does not match the actual current password of the user");
        }
        return true;
    }

    /**
     * Registers a new user.
     *
     * @param user The user to register
     * @param roles The roles to assign to the user
     * @return The registered User entity
     */
    @Override
    public User registerUser(User user, Set<String> roles) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new UserAlreadyRegisteredException("Fail -> Username is already taken!");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new UserAlreadyRegisteredException("Fail -> Email is already in use!");
        }

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        setRoles(user,roles);
        return userRepository.saveAndFlush(user);
    }

    /**
     * Retrieves the Authentication object for the currently authenticated user.
     *
     * @return The Authentication object, or null if the user is not authenticated
     */
    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username The username of the user to retrieve
     * @return The User entity
     * @throws UserEntityNotFoundException if the user is not found
     */
    private User getUser(String username) {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new UserEntityNotFoundException("The user could not be found"));
    }

    /**
     * Sets the roles for a user based on the provided role names.
     *
     * @param user The user for whom to set the roles
     * @param roles The set of role names to assign to the user
     */
    private void setRoles(User user, Set<String> roles) {
        Set<Role> savedRoles = new HashSet<>();

        if (roles != null) {
            roles.forEach(role -> {
                if (ADMIN_ROLE_NAME.equals(role)) {
                    Role adminRole = roleRepository.findByRoleName(RoleName.ROLE_ADMIN)
                      .orElseThrow(() -> new RoleDoesntExistException("Fail! -> Cause: Admin Role could not be found."));
                    savedRoles.add(adminRole);
                } else if (USER_ROLE_NAME.equals(role)) {
                    Role userRole = roleRepository.findByRoleName(RoleName.ROLE_USER)
                      .orElseThrow(() -> new RoleDoesntExistException("Fail! -> Cause: User Role could not be found."));
                    savedRoles.add(userRole);
                }
            });

            user.setRoles(savedRoles);
        }
    }
}
