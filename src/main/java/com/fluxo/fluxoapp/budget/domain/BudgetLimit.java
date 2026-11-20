package com.fluxo.fluxoapp.budget.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "budget_limits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BudgetLimit {

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(nullable = false, updatable = false, length = 50)
    private String category;

    @Column(name = "limit_cents", nullable = false)
    private long limitCents;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public BudgetLimit(UUID userId, String category, long limitCents) {
        this.userId = userId;
        this.category = category;
        this.limitCents = limitCents;
    }

    @PrePersist
    void onCreate() {
        this.updatedAt = Instant.now();
    }
}
