package com.fluxo.fluxoapp.transactions.domain;

import java.util.Set;

public final class TransactionCategories {

    public static final Set<String> EXPENSE =
            Set.of("Alimentação", "Moradia", "Mobilidade", "Saúde", "Lazer", "Outros");

    public static final Set<String> INCOME =
            Set.of("Salário", "Renda extra", "Investimentos", "Outros");

    private TransactionCategories() {
    }

    public static boolean isValid(TransactionType type, String category) {
        Set<String> allowed = type == TransactionType.INCOME ? INCOME : EXPENSE;
        return allowed.contains(category);
    }
}
