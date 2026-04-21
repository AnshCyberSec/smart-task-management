package com.yourapp.taskmanager.service;

import com.yourapp.taskmanager.dto.request.LoginRequestDto;
import com.yourapp.taskmanager.dto.request.RegisterRequestDto;
import com.yourapp.taskmanager.dto.request.ForgotPasswordRequestDto;
import com.yourapp.taskmanager.dto.response.AuthResponseDto;

public interface AuthService {

    AuthResponseDto login(LoginRequestDto loginRequest);

    AuthResponseDto register(RegisterRequestDto registerRequest);

    void logout(String token);

    void forgotPassword(ForgotPasswordRequestDto request);

    void resetPassword(String token, String newPassword);

    AuthResponseDto refreshToken(String refreshToken);
}