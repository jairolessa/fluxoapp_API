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
        Instant occurredAt,
        LocationDto location
) {
    public static TransactionResponse from(Transaction t) {
        LocationDto location = t.getLatitude() == null
                ? null
                : new LocationDto(t.getLatitude(), t.getLongitude(), t.getLocationLabel());
        return new TransactionResponse(t.getId(), t.getType(), t.getCategory(), t.getDescription(),
                t.getAmountCents(), t.getOccurredAt(), location);
    }
}
