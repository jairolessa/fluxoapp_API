package com.fluxo.fluxoapp.categories.service;

import com.fluxo.fluxoapp.categories.repository.CategoryRepository;
import com.fluxo.fluxoapp.users.event.UserDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CategoryAccountCleanup {

    private final CategoryRepository repository;

    public CategoryAccountCleanup(CategoryRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onUserDeleted(UserDeletedEvent event) {
        repository.deleteAllByUserId(event.userId());
    }
}
