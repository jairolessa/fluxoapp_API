package com.fluxo.fluxoapp.categories.event;

import com.fluxo.fluxoapp.transactions.domain.TransactionType;

import java.util.UUID;

/**
 * Publicado dentro da mesma transação quando uma categoria é renomeada ou excluída.
 * Na exclusão, {@code removed} é true e {@code newName} é a categoria que recebe as movimentações.
 */
public record CategoryChangedEvent(UUID userId, TransactionType type, String oldName, String newName, boolean removed) {
}
