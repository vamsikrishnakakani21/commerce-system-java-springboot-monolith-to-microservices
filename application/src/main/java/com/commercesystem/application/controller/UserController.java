package com.commercesystem.application.controller;


import com.commercesystem.common.dto.ApiResponse;
import com.commercesystem.user.dto.UserResponse;
import com.commercesystem.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/id/{id}")
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetailsById(@PathVariable Long id) {
        UserResponse userResponse = userService.getUserById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User Details fetched successfully",
                        userResponse
                )
        );
    }

    @GetMapping("/user/{username}")
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetailsByName(@PathVariable String username) {
        UserResponse userResponse = userService.getUserByName(username);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User Details fetched successfully",
                        userResponse
                )
        );
    }

}
