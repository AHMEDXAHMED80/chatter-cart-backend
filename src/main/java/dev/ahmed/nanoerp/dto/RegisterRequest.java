package dev.ahmed.nanoerp.dto;
import java.time.LocalDate;

import dev.ahmed.nanoerp.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
public class RegisterRequest {
    
    @NotBlank
    public String fullName;

    @Email @NotBlank
    public String email;

    @NotBlank
    public String password;

    @Past
    public LocalDate birthdate;

    @NotNull
    public User.Role role;

    @NotNull
    public User.GENDER gender;

}


