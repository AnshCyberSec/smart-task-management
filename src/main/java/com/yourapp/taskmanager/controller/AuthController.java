package com.yourapp.taskmanager.controller;

import com.yourapp.taskmanager.dto.request.LoginRequestDto;
import com.yourapp.taskmanager.dto.request.RegisterRequestDto;
import com.yourapp.taskmanager.dto.request.ForgotPasswordRequestDto;
import com.yourapp.taskmanager.dto.response.ApiResponseDto;
import com.yourapp.taskmanager.dto.response.AuthResponseDto;
import com.yourapp.taskmanager.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> login(@Valid @RequestBody LoginRequestDto request) {
        AuthResponseDto response = authService.login(request);
        return ResponseEntity.ok(ApiResponseDto.success(response, "Login successful"));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> register(@Valid @RequestBody RegisterRequestDto request) {
        AuthResponseDto response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(response, "Registration successful"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>> logout(@RequestHeader("Authorization") String token) {
        // Remove "Bearer " prefix if present
        String jwtToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        authService.logout(jwtToken);
        return ResponseEntity.ok(ApiResponseDto.success(null, "Logout successful"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponseDto<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponseDto.success(null, "Password reset email sent successfully"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponseDto<Void>> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {
        authService.resetPassword(token, newPassword);
        return ResponseEntity.ok(ApiResponseDto.success(null, "Password reset successful"));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> refreshToken(@RequestHeader("Authorization") String token) {
        String refreshToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        AuthResponseDto response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(ApiResponseDto.success(response, "Token refreshed successfully"));
    }
    @GetMapping("/reset-password-page")
    public ResponseEntity<ApiResponseDto<Void>> showResetPage(@RequestParam String token) {
        // Just return success - frontend will handle
        return ResponseEntity.ok(ApiResponseDto.success(null, "Use token: " + token));
    }
}