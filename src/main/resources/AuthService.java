package com.yourapp.taskmanager.service;

import com.yourapp.taskmanager.dto.request.LoginRequestDto;
import com.yourapp.taskmanager.dto.request.RegisterRequestDto;
import com.yourapp.taskmanager.dto.response.AuthResponseDto;
import com.yourapp.taskmanager.dto.response.UserResponseDto;

public interface AuthService {

    // Register new user
    UserResponseDto register(RegisterRequestDto request);

    // Login user and return JWT token
    AuthResponseDto login(LoginRequestDto request);

    // Logout user
    void logout(String token);

    // Forgot password - generate reset token
    void forgotPassword(String email);

    // Reset password using token
    void resetPassword(String token, String newPassword);

    // Validate current user
    UserResponseDto getCurrentUser(String email);
}