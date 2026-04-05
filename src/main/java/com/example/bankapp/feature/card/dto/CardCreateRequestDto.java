package com.example.bankapp.feature.card.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardCreateRequestDto(
        @NotBlank String cardNumber,
        @NotNull @Future LocalDate expiryDate,
        @NotNull @DecimalMin("0.00") BigDecimal initialBalance,
        @NotNull Long ownerId) {
}
