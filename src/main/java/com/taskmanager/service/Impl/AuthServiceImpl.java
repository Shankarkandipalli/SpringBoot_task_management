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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<?> register(LoginRequest loginRequest) {

        if (userRepository.findByEmail(loginRequest.getEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }
        User user = User.builder()
                .email(loginRequest.getEmail())
                .password(passwordEncoder.encode(loginRequest.getPassword()))
                .build();
        if (loginRequest.getRole() == null) {
            user.setRole(Role.USER);
        }else if (loginRequest.getRole().equals(Role.ADMIN)) {
            user.setRole(Role.ADMIN);
        } else {
            user.setRole(Role.USER);
        }

        User savedUser = userRepository.save(user);
        UserDTO userDto = UserDTO.builder()
                .email(savedUser.getEmail())
                .Role(savedUser.getRole())
                .build();

        return ApiResponse.builder()
                .message("User registered successfully")
                .statusCode(200)
                .data(userDto)
                .build();
    }

    @Override
    public ApiResponse<?> login(
            LoginRequest loginRequest,
            HttpServletRequest request) {

        // 1. Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        // 2. Get user from database
        User user = userRepository.findByEmail(
                loginRequest.getEmail()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        // 3. Return response
        return ApiResponse.builder()
                .statusCode(200)
                .message("Login successful")
                .data(user)
                .build();
    }
}
