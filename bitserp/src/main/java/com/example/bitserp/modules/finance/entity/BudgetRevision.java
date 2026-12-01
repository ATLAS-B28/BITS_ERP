package com.example.bitserp.modules.finance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "budget_revisions")
@Getter
@Setter
public class BudgetRevision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(name = "budget_id", nullable = false) private Integer budgetId;
    @Column(name = "old_amount", nullable = false) private BigDecimal oldAmount;
    @Column(name = "new_amount", nullable = false) private BigDecimal newAmount;
    @Column(nullable = false) private String reason;
    @Column(name = "changed_by") private UUID changedBy;
    @CreationTimestamp
    @Column(name = "changed_at", updatable = false) private OffsetDateTime changedAt;
}
