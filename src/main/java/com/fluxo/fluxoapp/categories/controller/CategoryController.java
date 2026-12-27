package com.fluxo.fluxoapp.categories.controller;

import com.fluxo.fluxoapp.categories.dto.CategoryListResponse;
import com.fluxo.fluxoapp.categories.dto.CategoryResponse;
import com.fluxo.fluxoapp.categories.dto.CreateCategoryRequest;
import com.fluxo.fluxoapp.categories.dto.RenameCategoryRequest;
import com.fluxo.fluxoapp.categories.service.CategoryService;
import com.fluxo.fluxoapp.shared.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public CategoryListResponse list() {
        return new CategoryListResponse(CategoryService.MAX_PER_TYPE,
                service.list(CurrentUser.id()).stream().map(CategoryResponse::from).toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CreateCategoryRequest req) {
        return CategoryResponse.from(service.create(CurrentUser.id(), req.type(), req.name()));
    }

    @PatchMapping("/{id}")
    public CategoryResponse rename(@PathVariable UUID id, @Valid @RequestBody RenameCategoryRequest req) {
        return CategoryResponse.from(service.rename(CurrentUser.id(), id, req.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(CurrentUser.id(), id);
    }
}
