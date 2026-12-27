package com.fluxo.fluxoapp.transactions.service;

import com.fluxo.fluxoapp.categories.service.CategoryService;
import com.fluxo.fluxoapp.shared.web.ApiException;
import com.fluxo.fluxoapp.transactions.domain.Transaction;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import com.fluxo.fluxoapp.transactions.dto.CreateTransactionRequest;
import com.fluxo.fluxoapp.transactions.dto.LocationDto;
import com.fluxo.fluxoapp.transactions.dto.UpdateTransactionRequest;
import com.fluxo.fluxoapp.transactions.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Instant MIN = Instant.parse("1900-01-01T00:00:00Z");
    private static final Instant MAX = Instant.parse("2999-12-31T23:59:59Z");
    private static final int MAX_RESULTS = 1000;

    private final TransactionRepository repository;

    private final CategoryService categories;

    public TransactionService(TransactionRepository repository, CategoryService categories) {
        this.repository = repository;
        this.categories = categories;
    }

    @Transactional
    public Transaction create(UUID userId, CreateTransactionRequest req) {
        requireValidCategory(userId, req.type(), req.category());
        LocationDto location = req.location();
        return repository.save(new Transaction(userId, req.type(), req.category(), req.description(),
                req.amountInCents(), req.occurredAt(),
                location != null ? location.latitude() : null,
                location != null ? location.longitude() : null,
                location != null ? location.label() : null));
    }

    @Transactional(readOnly = true)
    public List<Transaction> list(UUID userId, Instant from, Instant to) {
        return repository.findByUserIdAndOccurredAtBetweenOrderByOccurredAtDescIdDesc(
                userId, from != null ? from : MIN, to != null ? to : MAX, PageRequest.of(0, MAX_RESULTS));
    }

    @Transactional
    public Transaction update(UUID userId, UUID id, UpdateTransactionRequest req) {
        Transaction t = repository.findByIdAndUserId(id, userId).orElseThrow(TransactionService::notFound);
        if (req.category() != null) {
            requireValidCategory(userId, t.getType(), req.category());
            t.changeCategory(req.category());
        }
        if (req.description() != null) {
            t.changeDescription(req.description());
        }
        if (req.amountInCents() != null) {
            t.changeAmountCents(req.amountInCents());
        }
        if (req.occurredAt() != null) {
            t.changeOccurredAt(req.occurredAt());
        }
        return t;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        if (repository.deleteByIdAndUserId(id, userId) == 0) {
            throw notFound();
        }
    }

    private void requireValidCategory(UUID userId, TransactionType type, String category) {
        if (!categories.names(userId, type).contains(category)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CATEGORY", "Categoria inválida para este tipo de transação");
        }
    }

    private static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND", "Transação não encontrada");
    }
}
