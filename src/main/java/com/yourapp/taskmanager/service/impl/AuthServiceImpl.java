package com.yourapp.taskmanager.service.impl;

import com.yourapp.taskmanager.config.JwtTokenProvider;
import com.yourapp.taskmanager.dto.request.LoginRequestDto;
import com.yourapp.taskmanager.dto.request.RegisterRequestDto;
import com.yourapp.taskmanager.dto.request.ForgotPasswordRequestDto;
import com.yourapp.taskmanager.dto.response.AuthResponseDto;
import com.yourapp.taskmanager.entity.User;
import com.yourapp.taskmanager.entity.PasswordResetToken;
import com.yourapp.taskmanager.enums.RoleType;
import com.yourapp.taskmanager.exception.BadRequestException;
import com.yourapp.taskmanager.exception.ResourceNotFoundException;
import com.yourapp.taskmanager.exception.UnauthorizedException;
import com.yourapp.taskmanager.repository.UserRepository;
import com.yourapp.taskmanager.repository.PasswordResetTokenRepository;
import com.yourapp.taskmanager.service.AuthService;
import com.yourapp.taskmanager.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtTokenProvider tokenProvider,
                           UserRepository userRepository,
                           PasswordResetTokenRepository resetTokenRepository,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Override
    public AuthResponseDto login(LoginRequestDto loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", loginRequest.getEmail()));

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("User logged in successfully: {}", user.getEmail());

        return new AuthResponseDto(jwt, user.getId(), user.getEmail(), user.getUsername(), user.getRole().name());
    }

    @Override
    public AuthResponseDto register(RegisterRequestDto registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFullName(registerRequest.getFullName());
        user.setRole(RoleType.USER);
        user.setActive(true);
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getEmail());

        try {
            emailService.sendWelcomeEmail(savedUser.getEmail(), savedUser.getUsername());
        } catch (Exception e) {
            log.error("Failed to send welcome email: {}", e.getMessage());
        }

        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail(registerRequest.getEmail());
        loginRequest.setPassword(registerRequest.getPassword());

        return login(loginRequest);
    }

    @Override
    public void logout(String token) {
        log.info("User logged out");
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // ✅ Delete existing token using native query
        resetTokenRepository.deleteByUserId(user.getId());

        // ✅ Force flush to ensure delete is executed before insert
        resetTokenRepository.flush();

        // Generate new reset token
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));
        resetToken.setUsed(false);

        resetTokenRepository.save(resetToken);

        log.info("==========================================");
        log.info("PASSWORD RESET TOKEN FOR: {}", user.getEmail());
        log.info("TOKEN: {}", token);
        log.info("==========================================");

        // Send email
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), token);
            log.info("Password reset email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = resetTokenRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid or expired token"));

        if (resetToken.isExpired()) {
            throw new BadRequestException("Token has expired");
        }

        if (resetToken.isUsed()) {
            throw new BadRequestException("Token has already been used");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    @Override
    public AuthResponseDto refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        Long userId = tokenProvider.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(), null, null
        );

        String newToken = tokenProvider.generateToken(authentication);

        return new AuthResponseDto(newToken, user.getId(), user.getEmail(), user.getUsername(), user.getRole().name());
    }
}