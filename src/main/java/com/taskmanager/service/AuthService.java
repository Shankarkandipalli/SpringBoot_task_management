package com.taskmanager.service;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    ApiResponse<?> register(LoginRequest loginRequest);

    ApiResponse<?> login(LoginRequest loginRequest, HttpServletRequest request);

}
