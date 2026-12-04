package dev.ajaykotian.hedwig.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;


@Tag(name = "Users", description = "Your profile and your contacts")
@RestController
@RequestMapping("/api")
class UserController {

    // Calling User temporary header for dev testing
    private static final String USER_ID = "X-User-Id";

    private final UserService userService;

    UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get your own profile")
    @GetMapping("/me")
    UserResponse getMe(@RequestHeader(USER_ID) UUID userId) {
        return userService.getMe(userId);
    }

    @Operation(summary = "Change your name and/or about", description = "Fields you leave out stay unchanged.")
    @PatchMapping("/me")
    UserResponse updateMe(@RequestHeader(USER_ID) UUID userId,
                          @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(userId, request);
    }

    @Operation(summary = "List your contacts", description = "Everyone except you who has set up a profile, A–Z.")
    @GetMapping("/users")
    List<UserResponse> getContacts(@RequestHeader(USER_ID) UUID userId) {
        return userService.getContacts(userId);
    }
}