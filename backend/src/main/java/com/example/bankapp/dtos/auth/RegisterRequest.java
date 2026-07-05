package com.example.bankapp.dtos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire") String username,
        @Email(message = "Email invalide") @NotBlank(message = "L'email est obligatoire") String email,
        @Size(min = 4, message = "Le mot de passe doit contenir au moins 4 caractères") String password
) {}
