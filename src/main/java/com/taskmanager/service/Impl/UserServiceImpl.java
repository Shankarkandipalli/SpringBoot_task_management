package com.taskmanager.service.Impl;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.UserDTO;
import com.taskmanager.exception.NotFoundException;
import com.taskmanager.model.User;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.UsersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserServiceImpl implements UsersService {

    private final UserRepository userRepository;

    @Override
    public ApiResponse<List<UserDTO>> getAllUsers() {

        List<UserDTO> userDTOS = userRepository.findAll().stream()
                .map(this::mapUserToUserDTO)
                .toList();


        return new ApiResponse<>(200, "Users retreived successfully", userDTOS);
    }

    @Override
    public ApiResponse<UserDTO> getMyProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new NotFoundException("User not found"));

        return new ApiResponse<>(200, "profile retreived", mapUserToUserDTO(user));
    }


    @Override
    public ApiResponse<UserDTO> updateUserProfile(String email, UserDTO userDTO) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new NotFoundException("User not found"));

        if(userDTO.getEmail() != null) user.setEmail(userDTO.getEmail());

        User updatedUser = userRepository.save(user);
        UserDTO updatedUserDto = mapUserToUserDTO(updatedUser);

        return new ApiResponse<>(200, "profile updated successfully", updatedUserDto);


    }


    private UserDTO mapUserToUserDTO(User user){
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setEmail(user.getEmail());
        userDTO.setRole(user.getRole());
        return userDTO;
    }
}
