package com.fluxo.fluxoapp.budget.service;

import com.fluxo.fluxoapp.budget.domain.BudgetLimit;
import com.fluxo.fluxoapp.budget.repository.BudgetLimitRepository;
import com.fluxo.fluxoapp.categories.service.CategoryService;
import com.fluxo.fluxoapp.shared.web.ApiException;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class BudgetService {

    private final BudgetLimitRepository repository;

    private final CategoryService categories;

    public BudgetService(BudgetLimitRepository repository, CategoryService categories) {
        this.repository = repository;
        this.categories = categories;
    }

    /** Devolve null enquanto o usuário nunca salvou um orçamento. */
    @Transactional(readOnly = true)
    public Map<String, Long> get(UUID userId) {
        return toMap(repository.findByUserId(userId));
    }

    @Transactional
    public Map<String, Long> replace(UUID userId, Map<String, Long> limits) {
        List<String> allowed = categories.names(userId, TransactionType.EXPENSE);
        for (String category : limits.keySet()) {
            if (!allowed.contains(category)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CATEGORY", "Categoria inválida: " + category);
            }
        }
        repository.deleteAllByUserId(userId);
        List<BudgetLimit> saved = repository.saveAll(
                limits.entrySet().stream().map(e -> new BudgetLimit(userId, e.getKey(), e.getValue())).toList());
        return toMap(saved);
    }

    private static Map<String, Long> toMap(List<BudgetLimit> items) {
        if (items.isEmpty()) {
            return null;
        }
        Map<String, Long> map = new TreeMap<>();
        items.forEach(i -> map.put(i.getCategory(), i.getLimitCents()));
        return map;
    }
}
