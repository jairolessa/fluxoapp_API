package com.fluxo.fluxoapp.transactions.service;

import com.fluxo.fluxoapp.transactions.repository.TransactionRepository;
import com.fluxo.fluxoapp.users.event.UserDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionAccountCleanup {

    private final TransactionRepository repository;

    public TransactionAccountCleanup(TransactionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onUserDeleted(UserDeletedEvent event) {
        repository.deleteAllByUserId(event.userId());
    }
}
