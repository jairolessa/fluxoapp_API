package com.fluxo.fluxoapp.transactions.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateTransactionRequest(
        @Size(min = 1, max = 50) String category,
        @Size(min = 2, max = 120) String description,
        @Positive @Max(100_000_000_000L) Long amountInCents,
        Instant occurredAt
) {
}
