package com.fluxo.fluxoapp.budget.service;

import com.fluxo.fluxoapp.budget.repository.BudgetLimitRepository;
import com.fluxo.fluxoapp.users.event.UserDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BudgetAccountCleanup {

    private final BudgetLimitRepository repository;

    public BudgetAccountCleanup(BudgetLimitRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onUserDeleted(UserDeletedEvent event) {
        repository.deleteAllByUserId(event.userId());
    }
}
