package com.fluxo.fluxoapp.budget.repository;

import com.fluxo.fluxoapp.budget.domain.BudgetLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BudgetLimitRepository extends JpaRepository<BudgetLimit, UUID> {

    List<BudgetLimit> findByUserId(UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from BudgetLimit b where b.userId = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
