package com.smartqa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "username is required")
    @Size(min = 3, max = 20, message = "username must be 3-20 characters")
    private String username;

    @NotBlank(message = "password is required")
    @Size(min = 6, max = 32, message = "password must be 6-32 characters")
    private String password;

    private String nickname;

    @Email(message = "invalid email format")
    private String email;
}
