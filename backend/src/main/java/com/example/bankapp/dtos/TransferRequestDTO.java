package com.example.bankapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

// DTO pour une demande de virement entre deux comptes
public record TransferRequestDTO(
        @NotBlank(message = "Le compte source est obligatoire") String fromAccountId,
        @NotBlank(message = "Le compte destinataire est obligatoire") String toAccountId,
        @Positive(message = "Le montant doit être strictement positif") double amount,
        String description
) {}
