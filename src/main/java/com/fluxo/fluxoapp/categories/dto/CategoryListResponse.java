package com.fluxo.fluxoapp.categories.dto;

import java.util.List;

public record CategoryListResponse(int maxPerType, List<CategoryResponse> categories) {
}
