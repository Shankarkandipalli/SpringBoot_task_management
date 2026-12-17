package com.taskmanager.dtos;

import com.taskmanager.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequest {

    @NotNull(message = "please provide valid email")
    @Email(message = "Email should be valid")
    private String Email;
    private String password;
    private Role role;
}
