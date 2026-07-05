package com.example.bankapp.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerDTO(
        Long id,
        @NotBlank(message = "Le prénom est obligatoire") String firstName,
        @NotBlank(message = "Le nom est obligatoire") String lastName,
        @Email(message = "Email invalide") @NotBlank(message = "L'email est obligatoire") String email
) {}
