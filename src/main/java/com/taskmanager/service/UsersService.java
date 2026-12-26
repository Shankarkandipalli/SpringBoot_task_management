package com.taskmanager.service;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.UserDTO;

import java.util.List;

public interface UsersService {

    ApiResponse<List<UserDTO>> getAllUsers();

    ApiResponse<UserDTO> getMyProfile(String email);

    ApiResponse<UserDTO> updateUserProfile(String email, UserDTO userDTO);

}
