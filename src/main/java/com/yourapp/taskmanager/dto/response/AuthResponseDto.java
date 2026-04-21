package com.yourapp.taskmanager.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long userId;
    private String email;
    private String username;
    private String role;

    public AuthResponseDto(String accessToken, Long userId, String email, String username, String role) {
        this.accessToken = accessToken;
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.role = role;
    }
}