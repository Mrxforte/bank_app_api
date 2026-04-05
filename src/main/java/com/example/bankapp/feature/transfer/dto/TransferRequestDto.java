package com.example.bankapp.feature.transfer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequestDto(
        @NotNull Long sourceCardId,
        @NotNull Long targetCardId,
        @NotNull @DecimalMin("0.01") BigDecimal amount) {

    @AssertTrue(message = "Source and target cards must be different")
    public boolean isDifferentCards() {
        return sourceCardId != null && targetCardId != null && !sourceCardId.equals(targetCardId);
    }
}
