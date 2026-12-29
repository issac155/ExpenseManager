package com.expensemanager.auth.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class Dtos {

    private Dtos() {

    }

    public record RegisterRequest(
            @NotBlank(message = "Enter a username.")
            @Size(min = 3, max = 30,
                    message = "Username must be 3 to 30 characters.")
            @Pattern(regexp = "^[A-Za-z0-9_.]+$", message = "Use letters, numbers, dots or underscores.")
            String username,
            @Email(message = "Enter a valid email.")
            @Size(max = 254)
            String email,
            @NotBlank(message = "Enter a password.")
            @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters.")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Use at least one letter and one number.")
            String password
            ) {

    }

    public record LoginRequest(
            @NotBlank
            @Size(max = 64)
            String username,
            @NotBlank
            @Size(max = 64)
            String password
            ) {

    }

    public record UserResponse(
            Long id,
            String username,
            String email
            ) {

    }

    public record TokenResponse(String access, String refresh, long expiresIn) {

    }

    public record RefreshRequest(
            @NotBlank
            String refresh
            ) {

    }
}
