package com.example.ecommerce.user_service.controller;

import com.example.ecommerce.user_service.dto.UserResponse;
import com.example.ecommerce.user_service.entity.User;
import com.example.ecommerce.user_service.exception.UserNotFoundException;
import com.example.ecommerce.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Authenticated user profile APIs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserRepository userRepository;

    @GetMapping("/me")
    @Operation(summary = "Get the current user", description = "Returns the profile for the authenticated user.")
    public ResponseEntity<UserResponse> getCurrentUser(
            @Parameter(description = "Authenticated user ID", required = true, example = "7")
            @RequestHeader("X-User-Id") Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with id: " + userId));

        return ResponseEntity.ok(new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        ));
    }
}
