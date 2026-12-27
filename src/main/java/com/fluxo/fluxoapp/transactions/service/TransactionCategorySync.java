package com.fluxo.fluxoapp.transactions.service;

import com.fluxo.fluxoapp.categories.event.CategoryChangedEvent;
import com.fluxo.fluxoapp.transactions.repository.TransactionRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TransactionCategorySync {

    private final TransactionRepository repository;

    public TransactionCategorySync(TransactionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onCategoryChanged(CategoryChangedEvent event) {
        repository.moveCategory(event.userId(), event.type(), event.oldName(), event.newName(), Instant.now());
    }
}
