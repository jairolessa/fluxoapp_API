package com.fluxo.fluxoapp.budget.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Map;

public record BudgetRequest(
        @NotNull Map<@NotBlank String, @NotNull @PositiveOrZero @Max(100_000_000_000L) Long> limits
) {
}
