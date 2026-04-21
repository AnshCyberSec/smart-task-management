package com.yourapp.taskmanager.controller;

import com.yourapp.taskmanager.dto.request.UserCreateRequestDto;
import com.yourapp.taskmanager.dto.request.UserUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.ApiResponseDto;
import com.yourapp.taskmanager.dto.response.UserResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;
import com.yourapp.taskmanager.security.CustomUserDetails;
import com.yourapp.taskmanager.service.UserService;
import com.yourapp.taskmanager.exception.UnauthorizedException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        if (currentUser == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        UserResponseDto user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponseDto.success(user, "Current user retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        if (currentUser == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        // Manual authorization check
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = currentUser.getId().equals(id);

        if (!isAdmin && !isOwner) {
            throw new UnauthorizedException("You don't have permission to view this user");
        }

        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponseDto.success(user, "User retrieved successfully"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<PageResponseDto<UserResponseDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponseDto<UserResponseDto> users = userService.getAllUsers(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponseDto.success(users, "Users retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> createUser(
            @Valid @RequestBody UserCreateRequestDto request) {
        UserResponseDto user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(user, "User created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDto request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        if (currentUser == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = currentUser.getId().equals(id);

        if (!isAdmin && !isOwner) {
            throw new UnauthorizedException("You don't have permission to update this user");
        }

        UserResponseDto updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponseDto.success(updatedUser, "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponseDto.success(null, "User deleted successfully"));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<Void>> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok(ApiResponseDto.success(null, "User activated successfully"));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<Void>> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponseDto.success(null, "User deactivated successfully"));
    }
}