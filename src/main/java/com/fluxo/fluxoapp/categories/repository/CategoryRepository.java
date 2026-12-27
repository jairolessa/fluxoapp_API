package com.fluxo.fluxoapp.categories.repository;

import com.fluxo.fluxoapp.categories.domain.Category;
import com.fluxo.fluxoapp.transactions.domain.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByUserIdOrderBySortOrder(UUID userId);

    Optional<Category> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserId(UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Category c where c.userId = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
