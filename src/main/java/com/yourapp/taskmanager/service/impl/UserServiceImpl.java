package com.yourapp.taskmanager.service.impl;

import com.yourapp.taskmanager.dto.request.UserCreateRequestDto;
import com.yourapp.taskmanager.dto.request.UserUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.UserResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;
import com.yourapp.taskmanager.entity.User;
import com.yourapp.taskmanager.exception.BadRequestException;
import com.yourapp.taskmanager.exception.ResourceNotFoundException;
import com.yourapp.taskmanager.exception.UnauthorizedException;
import com.yourapp.taskmanager.mapper.UserMapper;
import com.yourapp.taskmanager.repository.UserRepository;
import com.yourapp.taskmanager.service.UserService;
import com.yourapp.taskmanager.util.PaginationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDto createUser(UserCreateRequestDto request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        user.setActive(request.isActive());
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);
        log.info("Admin created user: {}", savedUser.getEmail());

        return userMapper.toResponseDto(savedUser);
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (user.isDeleted()) {
            throw new ResourceNotFoundException("User", "id", id);
        }

        return userMapper.toResponseDto(user);
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (user.isDeleted()) {
            throw new ResourceNotFoundException("User", "email", email);
        }

        return userMapper.toResponseDto(user);
    }

    @Override
    public PageResponseDto<UserResponseDto> getAllUsers(int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PaginationUtil.createPageable(page, size, sortBy, sortDir);
        Page<User> userPage = userRepository.findAll(pageable);

        // Filter out soft deleted users and convert to DTO
        List<UserResponseDto> userDtos = userPage.getContent()
                .stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());

        // Create new Page object with filtered content
        Page<UserResponseDto> responsePage = new PageImpl<>(userDtos, pageable, userDtos.size());

        return PaginationUtil.toPageResponse(responsePage);
    }

    @Override
    public UserResponseDto updateUser(Long id, UserUpdateRequestDto request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (user.isDeleted()) {
            throw new ResourceNotFoundException("User", "id", id);
        }

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getUsername() != null) {
            if (userRepository.existsByUsername(request.getUsername()) &&
                    !user.getUsername().equals(request.getUsername())) {
                throw new BadRequestException("Username is already taken");
            }
            user.setUsername(request.getUsername());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", updatedUser.getEmail());

        return userMapper.toResponseDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.softDelete();
        user.setActive(false);
        userRepository.save(user);

        log.info("User soft deleted successfully: {}", user.getEmail());
    }

    @Override
    public void activateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setActive(true);
        userRepository.save(user);

        log.info("User activated successfully: {}", user.getEmail());
    }

    @Override
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setActive(false);
        userRepository.save(user);

        log.info("User deactivated successfully: {}", user.getEmail());
    }

    @Override
    public UserResponseDto getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null) {
                throw new UnauthorizedException("No authentication found");
            }

            String email = authentication.getName();

            // Debug logging
            log.info("Authentication name: {}", email);
            log.info("Authentication principal: {}", authentication.getPrincipal());
            log.info("Authentication authorities: {}", authentication.getAuthorities());

            if (email == null || email.equals("anonymousUser")) {
                throw new UnauthorizedException("User not authenticated");
            }

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

            return userMapper.toResponseDto(user);

        } catch (Exception e) {
            log.error("Error in getCurrentUser: {}", e.getMessage());
            throw new UnauthorizedException("Current user not found: " + e.getMessage());
        }
    }
}