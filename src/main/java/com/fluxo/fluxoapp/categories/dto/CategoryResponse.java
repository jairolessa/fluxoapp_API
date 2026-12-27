package com.fluxo.fluxoapp.categories.dto;

import com.fluxo.fluxoapp.categories.domain.Category;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;

import java.util.UUID;

public record CategoryResponse(UUID id, TransactionType type, String name, boolean fixed) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getType(), c.getName(), c.isFixed());
    }
}
