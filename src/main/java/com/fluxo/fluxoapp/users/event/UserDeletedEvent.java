package com.fluxo.fluxoapp.users.event;

import java.util.UUID;

/** Publicado antes de a conta ser removida. Cada módulo que guarda dados do usuário apaga os seus. */
public record UserDeletedEvent(UUID userId) {
}
