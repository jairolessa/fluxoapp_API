package com.fluxo.fluxoapp.categories.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameCategoryRequest(
        @NotBlank(message = "Informe o nome da categoria") @Size(max = 30, message = "Use até 30 caracteres") String name
) {
}
