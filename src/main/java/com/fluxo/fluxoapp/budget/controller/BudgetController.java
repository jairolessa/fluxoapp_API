package com.fluxo.fluxoapp.budget.controller;

import com.fluxo.fluxoapp.budget.dto.BudgetRequest;
import com.fluxo.fluxoapp.budget.dto.BudgetResponse;
import com.fluxo.fluxoapp.budget.service.BudgetService;
import com.fluxo.fluxoapp.shared.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/budget")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    @GetMapping
    public BudgetResponse get() {
        return new BudgetResponse(service.get(CurrentUser.id()));
    }

    @PutMapping
    public BudgetResponse replace(@Valid @RequestBody BudgetRequest req) {
        return new BudgetResponse(service.replace(CurrentUser.id(), req.limits()));
    }
}
