package com.fluxo.fluxoapp.transactions.dto;

import com.fluxo.fluxoapp.transactions.domain.Transaction;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;

import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        String category,
        String description,
        long amountInCents,
        Instant occurredAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getCategory(), t.getDescription(),
                t.getAmountCents(), t.getOccurredAt());
    }
}
