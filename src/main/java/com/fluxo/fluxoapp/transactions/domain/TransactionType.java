package com.fluxo.fluxoapp.transactions.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum TransactionType {
    INCOME, EXPENSE;

    @JsonValue
    public String toJson() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static TransactionType fromJson(String value) {
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
