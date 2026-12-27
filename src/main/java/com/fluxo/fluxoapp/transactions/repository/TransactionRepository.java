package com.fluxo.fluxoapp.transactions.repository;

import com.fluxo.fluxoapp.transactions.domain.Transaction;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    List<Transaction> findByUserIdAndOccurredAtBetweenOrderByOccurredAtDescIdDesc(
            UUID userId, Instant from, Instant to, Pageable pageable);

    long deleteByIdAndUserId(UUID id, UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Transaction t where t.userId = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Transaction t
               set t.category = :newName, t.updatedAt = :now, t.version = t.version + 1
             where t.userId = :userId and t.type = :type and t.category = :oldName""")
    void moveCategory(@Param("userId") UUID userId, @Param("type") TransactionType type,
                      @Param("oldName") String oldName, @Param("newName") String newName,
                      @Param("now") Instant now);
}
