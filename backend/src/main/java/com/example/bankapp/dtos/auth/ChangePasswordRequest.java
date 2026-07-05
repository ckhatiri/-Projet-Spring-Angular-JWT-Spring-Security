package com.example.bankapp.dtos.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "L'ancien mot de passe est obligatoire") String currentPassword,
        @Size(min = 4, message = "Le nouveau mot de passe doit contenir au moins 4 caractères") String newPassword
) {}
