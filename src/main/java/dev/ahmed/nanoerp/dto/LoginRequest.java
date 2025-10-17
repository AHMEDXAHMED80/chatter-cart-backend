package dev.ahmed.nanoerp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank
    public String password;
    @Email @NotBlank
    public String email;
}
