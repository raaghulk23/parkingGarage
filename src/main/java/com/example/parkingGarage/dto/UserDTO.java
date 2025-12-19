package com.example.parkingGarage.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    @NotBlank(message = "first name is mandatory")
    @Size (min = 2, max = 30, message = "first name must be between 2 and 30 characters")
    private String firstName;

    @NotBlank(message = "last name is mandatory")
    @Size (min = 2, max = 30, message = "last name must be between 2 and 30 characters")
    private String lastName;

    @NotBlank(message = "email is mandatory")
    @Email(message = "email should be valid")
    private String email;

    @NotBlank(message = "password is mandatory")
    @Size (min = 8, message = "password must be at least 8 characters")
    private String password;
}
