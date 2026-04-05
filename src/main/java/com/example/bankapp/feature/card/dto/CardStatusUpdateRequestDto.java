package com.example.bankapp.feature.card.dto;

import com.example.bankapp.feature.card.entity.CardStatus;
import jakarta.validation.constraints.NotNull;

public record CardStatusUpdateRequestDto(@NotNull CardStatus status) {
}
