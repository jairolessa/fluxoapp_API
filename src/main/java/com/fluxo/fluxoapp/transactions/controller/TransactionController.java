package com.fluxo.fluxoapp.transactions.controller;

import com.fluxo.fluxoapp.shared.security.CurrentUser;
import com.fluxo.fluxoapp.transactions.dto.CreateTransactionRequest;
import com.fluxo.fluxoapp.transactions.dto.TransactionResponse;
import com.fluxo.fluxoapp.transactions.dto.UpdateTransactionRequest;
import com.fluxo.fluxoapp.transactions.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest req) {
        return TransactionResponse.from(service.create(CurrentUser.id(), req));
    }

    @GetMapping
    public List<TransactionResponse> list(@RequestParam(required = false) Instant from,
                                          @RequestParam(required = false) Instant to) {
        return service.list(CurrentUser.id(), from, to).stream().map(TransactionResponse::from).toList();
    }

    @PatchMapping("/{id}")
    public TransactionResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTransactionRequest req) {
        return TransactionResponse.from(service.update(CurrentUser.id(), id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(CurrentUser.id(), id);
    }
}
