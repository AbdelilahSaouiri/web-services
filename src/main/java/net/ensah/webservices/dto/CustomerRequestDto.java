package net.ensah.webservices.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequestDto(
        @NotBlank(message = "firstName required") String firstName,
        @NotBlank(message = "lastName required")                         String lastName,
        @NotBlank(message = "firstName required")
        @Email(message = "email must be valid")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password) {
}
