
package com.taskmanager.service.Impl;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.LoginRequest;
import com.taskmanager.dtos.UserDTO;
import com.taskmanager.enums.Role;
import com.taskmanager.exception.BadRequestException;
import com.taskmanager.model.User;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    // =========================
    // REGISTER USER
    // =========================

    @Override
    public ApiResponse<?> register(LoginRequest loginRequest) {

        // Check whether email already exists
        if (userRepository.findByEmail(loginRequest.getEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }

        // Create new user
        User user = User.builder()
                .email(loginRequest.getEmail())
                .password(passwordEncoder.encode(loginRequest.getPassword()))
                .build();

        log.info("Registration started for: {}", loginRequest.getEmail());

        log.info("Requested role: {}", loginRequest.getRole());

        if (loginRequest.getRole() == null) {
            user.setRole(Role.USER);
        } else if (loginRequest.getRole().equals(Role.ADMIN)) {
            user.setRole(Role.ADMIN);
        } else {
            user.setRole(Role.USER);
        }

        log.info("Assigned role: {}", user.getRole());

        // Save user
        User savedUser = userRepository.save(user);

        // Convert User to UserDTO
        UserDTO userDto = UserDTO.builder()
                .email(savedUser.getEmail())
                .Role(savedUser.getRole())
                .build();

        return ApiResponse.builder()
                .statusCode(201)
                .message("User registered successfully")
                .data(userDto)
                .build();
    }

    // =========================
    // LOGIN USER
    // =========================

    @Override
    public ApiResponse<?> login(
            LoginRequest loginRequest,
            HttpServletRequest request) {

        // 1. Authenticate user
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getEmail(),
                                loginRequest.getPassword()
                        )
                );

        // 2. Create SecurityContext
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        // 3. Set SecurityContext
        SecurityContextHolder.setContext(context);

        // 4. Save SecurityContext in HTTP Session
        request.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository
                        .SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        // 5. Get user from database
        User user = userRepository.findByEmail(
                loginRequest.getEmail()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        // 6. Create UserDTO
        UserDTO userDto = UserDTO.builder()
                .email(user.getEmail())
                .Role(user.getRole())
                .build();

        // 7. Return response
        return ApiResponse.builder()
                .statusCode(200)
                .message("Login successful")
                .data(userDto)
                .build();
    }
}
