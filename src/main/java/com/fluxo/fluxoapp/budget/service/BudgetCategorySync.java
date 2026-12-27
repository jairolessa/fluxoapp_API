package com.fluxo.fluxoapp.budget.service;

import com.fluxo.fluxoapp.budget.repository.BudgetLimitRepository;
import com.fluxo.fluxoapp.categories.event.CategoryChangedEvent;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BudgetCategorySync {

    private final BudgetLimitRepository repository;

    public BudgetCategorySync(BudgetLimitRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onCategoryChanged(CategoryChangedEvent event) {
        if (event.type() != TransactionType.EXPENSE) {
            return;
        }
        if (event.removed()) {
            repository.deleteByCategory(event.userId(), event.oldName());
            return;
        }
        repository.deleteByCategory(event.userId(), event.newName()); // limite órfão com o mesmo nome
        repository.renameCategory(event.userId(), event.oldName(), event.newName());
    }
}
