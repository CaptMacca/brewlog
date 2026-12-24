package brews.app.presentation.rest.controllers;

import brews.app.presentation.dto.user.UpdatePasswordRequest;
import brews.app.presentation.dto.user.UpdateUserDto;
import brews.app.presentation.dto.user.UserDetailsDto;
import brews.app.security.jwt.request.SignUpForm;
import brews.app.security.jwt.response.ResponseMessage;
import brews.domain.User;
import brews.domain.mapper.UserMapper;
import brews.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * The user api rest controller.
 */
@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
@Tag(name="User", description = "API for managing user details")
public final class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    /**
     * Returns the current user details.
     *
     * @return The UserDetailsDto object representing the current user
     */
    @GetMapping()
    @ResponseBody
    @Operation(description = "Get current user details", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<UserDetailsDto> getCurrentUserDetails() {
        return ResponseEntity.ok(userMapper.toUserDetailsResponse(userService.getCurrentUserDetails()));
    }

    /**
     * Updates the user details for a specific user.
     *
     * @param username The username of the user to update
     * @param updateUserDto The UpdateUserDto object containing the updated user details
     * @return The updated UserDetailsDto object
     */
    @PutMapping("/{username}")
    @ResponseBody
    @Operation(description = "Updates a user details", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<UserDetailsDto> updateUser(@PathVariable @NotNull String username, @RequestBody @Valid UpdateUserDto updateUserDto) {
        User user = userMapper.toUser(updateUserDto);
        return ResponseEntity.ok(userMapper.toUserDetailsResponse(userService.updateUserDetails(username, user)));
    }

    /**
     * Updates the password for the current user.
     *
     * @param updatePasswordRequest The UpdatePasswordRequest object containing the current and new passwords
     * @return A ResponseEntity indicating the success of the operation
     */
    @PostMapping("/password")
    @ResponseBody
    @Operation(description = "Updates a users password", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<Boolean> updatePassword(@RequestBody @Valid UpdatePasswordRequest updatePasswordRequest) {
        return ResponseEntity.ok(userService.updatePassword(updatePasswordRequest.getCurrentPassword(), updatePasswordRequest.getNewPassword()));
    }

    /**
     * Deletes a user identified by the username.
     *
     * @param username The username of the user to delete
     * @return A ResponseEntity with no content
     */
    @PostMapping("/signup")
    @ResponseBody
    @Operation(description = "Registers a new user account")
    public ResponseEntity<?> registerUser(@RequestBody @Valid SignUpForm signUpRequest) {

        User user = new User(
          signUpRequest.getFirstName(),
          signUpRequest.getSurname(),
          signUpRequest.getUsername(),
          signUpRequest.getEmail(),
          signUpRequest.getPassword());

        Set<String> roles = signUpRequest.getRoles();

        this.userService.registerUser(user, roles);

        return new ResponseEntity<>(new ResponseMessage("User registered successfully!"), HttpStatus.OK);
    }

}
