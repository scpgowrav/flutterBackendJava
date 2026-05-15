package com.ragitene.flutterbackendjava.user;

import com.ragitene.flutterbackendjava.common.ApiResponse;
import com.ragitene.flutterbackendjava.security.AuthenticatedUser;
import com.ragitene.flutterbackendjava.user.dto.UpdateMeRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    ApiResponse<UserProfile> getMe(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.success("User profile fetched successfully", userService.getMe(user.id()));
    }

    @PatchMapping("/me")
    ApiResponse<UserProfile> updateMe(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateMeRequest request
    ) {
        return ApiResponse.success("User profile updated successfully", userService.updateMe(user.id(), request));
    }

    @DeleteMapping("/me")
    ApiResponse<Void> deleteMe(@AuthenticationPrincipal AuthenticatedUser user) {
        userService.deleteMe(user.id());
        return ApiResponse.success("User deleted successfully");
    }
}
