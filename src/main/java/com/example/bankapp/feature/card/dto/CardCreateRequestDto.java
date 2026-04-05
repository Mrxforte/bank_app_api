package com.example.bankapp.feature.card.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardCreateRequestDto(
        @NotBlank @Pattern(regexp = "^\\d{16}$", message = "Card number must contain exactly 16 digits") String cardNumber,
        @NotNull @Future LocalDate expiryDate,
        @NotNull @DecimalMin("0.00") BigDecimal initialBalance,
        @NotNull Long ownerId) {
}
