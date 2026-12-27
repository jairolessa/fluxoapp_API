package com.fluxo.fluxoapp.categories.service;

import com.fluxo.fluxoapp.categories.domain.Category;
import com.fluxo.fluxoapp.categories.event.CategoryChangedEvent;
import com.fluxo.fluxoapp.categories.repository.CategoryRepository;
import com.fluxo.fluxoapp.shared.web.ApiException;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import com.fluxo.fluxoapp.users.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    /** Limite por tipo, para listas e gráficos continuarem legíveis. */
    public static final int MAX_PER_TYPE = 12;

    private static final List<String> DEFAULT_EXPENSE =
            List.of("Alimentação", "Moradia", "Mobilidade", "Saúde", "Lazer", Category.FALLBACK_NAME);
    private static final List<String> DEFAULT_INCOME =
            List.of("Salário", "Renda extra", "Investimentos", Category.FALLBACK_NAME);

    private final CategoryRepository repository;
    private final UserRepository users;
    private final ApplicationEventPublisher events;

    public CategoryService(CategoryRepository repository, UserRepository users, ApplicationEventPublisher events) {
        this.repository = repository;
        this.users = users;
        this.events = events;
    }

    /** "Outros" vem sempre por último. */
    @Transactional
    public List<Category> list(UUID userId) {
        ensureDefaults(userId);
        return repository.findByUserIdOrderBySortOrder(userId).stream()
                .sorted(Comparator.comparing(Category::isFixed))
                .toList();
    }

    @Transactional
    public List<String> names(UUID userId, TransactionType type) {
        return list(userId).stream().filter(c -> c.getType() == type).map(Category::getName).toList();
    }

    @Transactional
    public Category create(UUID userId, TransactionType type, String rawName) {
        lock(userId);
        ensureDefaults(userId);
        String name = rawName.trim();
        List<Category> sameType = ofType(userId, type);
        if (sameType.size() >= MAX_PER_TYPE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CATEGORY_LIMIT_REACHED",
                    "Você já atingiu o limite de " + MAX_PER_TYPE + " categorias deste tipo");
        }
        requireUnused(sameType, name, null);
        int next = sameType.stream().mapToInt(Category::getSortOrder).max().orElse(0) + 1;
        return repository.save(new Category(userId, type, name, next));
    }

    @Transactional
    public Category rename(UUID userId, UUID id, String rawName) {
        lock(userId);
        Category category = findEditable(userId, id);
        String name = rawName.trim();
        String oldName = category.getName();
        if (oldName.equals(name)) {
            return category;
        }
        requireUnused(ofType(userId, category.getType()), name, id);
        category.rename(name);
        repository.saveAndFlush(category);
        events.publishEvent(new CategoryChangedEvent(userId, category.getType(), oldName, name, false));
        return category;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        lock(userId);
        Category category = findEditable(userId, id);
        repository.delete(category);
        repository.flush();
        events.publishEvent(new CategoryChangedEvent(
                userId, category.getType(), category.getName(), Category.FALLBACK_NAME, true));
    }

    /** Cria as categorias iniciais no primeiro acesso, inclusive para contas antigas. */
    private void ensureDefaults(UUID userId) {
        if (repository.existsByUserId(userId)) {
            return;
        }
        // Trava o usuário para duas requisições simultâneas não criarem as categorias em dobro.
        lock(userId);
        if (repository.existsByUserId(userId)) {
            return;
        }
        List<Category> defaults = new ArrayList<>();
        DEFAULT_EXPENSE.forEach(n -> defaults.add(new Category(userId, TransactionType.EXPENSE, n, defaults.size())));
        DEFAULT_INCOME.forEach(n -> defaults.add(new Category(userId, TransactionType.INCOME, n, defaults.size())));
        repository.saveAllAndFlush(defaults);
    }

    private void lock(UUID userId) {
        users.lockById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "USER_NOT_FOUND", "Sessão inválida"));
    }

    private List<Category> ofType(UUID userId, TransactionType type) {
        return repository.findByUserIdOrderBySortOrder(userId).stream().filter(c -> c.getType() == type).toList();
    }

    private static void requireUnused(List<Category> sameType, String name, UUID ignoredId) {
        boolean taken = sameType.stream()
                .anyMatch(c -> !c.getId().equals(ignoredId) && c.getName().equalsIgnoreCase(name));
        if (taken) {
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_ALREADY_EXISTS", "Já existe uma categoria com esse nome");
        }
    }

    private Category findEditable(UUID userId, UUID id) {
        Category category = repository.findByIdAndUserId(id, userId).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Categoria não encontrada"));
        if (category.isFixed()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CATEGORY_FIXED", "A categoria Outros não pode ser alterada");
        }
        return category;
    }
}
