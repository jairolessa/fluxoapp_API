package com.fluxo.fluxoapp.categories.dto;

import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotNull TransactionType type,
        @NotBlank(message = "Informe o nome da categoria") @Size(max = 30, message = "Use até 30 caracteres") String name
) {
}
