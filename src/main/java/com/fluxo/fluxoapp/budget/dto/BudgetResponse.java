package com.fluxo.fluxoapp.budget.dto;

import java.util.Map;

public record BudgetResponse(Map<String, Long> limits) {
}
