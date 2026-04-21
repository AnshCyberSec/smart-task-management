package com.yourapp.taskmanager.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequestDto {

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullName;

    private String password;

    private String role;  // ADMIN, MANAGER, USER
}