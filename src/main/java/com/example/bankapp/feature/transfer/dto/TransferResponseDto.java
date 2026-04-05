package com.example.bankapp.feature.transfer.dto;

import com.example.bankapp.feature.transfer.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponseDto(
        Long id,
        Long sourceCardId,
        Long targetCardId,
        BigDecimal amount,
        TransferStatus status,
        LocalDateTime createdAt) {
}
