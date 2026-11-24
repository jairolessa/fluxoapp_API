package com.fluxo.fluxoapp.transactions.dto;

import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateTransactionRequest(
        @NotNull TransactionType type,
        @NotBlank @Size(max = 50) String category,
        @NotBlank @Size(min = 2, max = 120) String description,
        @NotNull @Positive @Max(100_000_000_000L) Long amountInCents,
        @NotNull Instant occurredAt,
        @Valid LocationDto location
) {
}
