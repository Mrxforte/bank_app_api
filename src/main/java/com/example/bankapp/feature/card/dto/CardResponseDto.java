package com.example.bankapp.feature.card.dto;

import com.example.bankapp.feature.card.entity.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardResponseDto(
        Long id,
        String cardNumber,
        BigDecimal balance,
        LocalDate expiryDate,
        CardStatus status,
        Long ownerId,
        String ownerName) {
}
