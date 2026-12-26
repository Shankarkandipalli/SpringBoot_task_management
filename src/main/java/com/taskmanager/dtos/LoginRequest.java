package com.taskmanager.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.taskmanager.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequest {

    @NotNull(message = "please provide valid email")
    @Email(message = "Email should be valid")
    @JsonProperty("Email")
    private String email;

    private String password;

    @JsonProperty("Role")
    private Role role;

}
