package com.fluxo.fluxoapp.identity.service;

import com.fluxo.fluxoapp.identity.repository.PasswordResetTokenRepository;
import com.fluxo.fluxoapp.users.event.UserDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IdentityAccountCleanup {

    private final PasswordResetTokenRepository repository;

    public IdentityAccountCleanup(PasswordResetTokenRepository repository) {
        this.repository = repository;
    }

    @EventListener
    void onUserDeleted(UserDeletedEvent event) {
        repository.deleteAllByUserId(event.userId());
    }
}
