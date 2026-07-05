package com.example.bankapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

// DTO pour les requêtes d'opérations (retrait, versement)
public record AccountOperationRequest(
        @NotBlank(message = "L'identifiant du compte est obligatoire") String accountId,
        @Positive(message = "Le montant doit être strictement positif") double amount,
        String description
) {}
