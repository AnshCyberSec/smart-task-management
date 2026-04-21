package com.yourapp.taskmanager.service;

import com.yourapp.taskmanager.dto.request.UserCreateRequestDto;
import com.yourapp.taskmanager.dto.request.UserUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.UserResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;

public interface UserService {

    UserResponseDto getUserById(Long id);

    UserResponseDto getUserByEmail(String email);

    PageResponseDto<UserResponseDto> getAllUsers(int page, int size, String sortBy, String sortDir);

    UserResponseDto createUser(UserCreateRequestDto request);  // ✅ Add this

    UserResponseDto updateUser(Long id, UserUpdateRequestDto request);

    void deleteUser(Long id);

    void activateUser(Long id);

    void deactivateUser(Long id);

    UserResponseDto getCurrentUser();
}