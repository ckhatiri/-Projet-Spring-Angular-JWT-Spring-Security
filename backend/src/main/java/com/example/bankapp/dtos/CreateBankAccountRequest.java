package com.example.bankapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

// DTO pour la création d'un compte
public record CreateBankAccountRequest(
        @NotBlank(message = "L'identifiant client est obligatoire") String customerId,
        @PositiveOrZero(message = "Le solde initial doit être positif") double initialBalance,
        @PositiveOrZero(message = "Le découvert/taux doit être positif") double overDraftOrInterestRate,
        @NotBlank(message = "Le type de compte est obligatoire (CA ou SA)") String accountType // "CA" ou "SA"
) {}
