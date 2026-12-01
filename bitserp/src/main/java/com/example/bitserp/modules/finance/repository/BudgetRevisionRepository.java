package com.example.bitserp.modules.finance.repository;

import com.example.bitserp.modules.finance.entity.BudgetRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRevisionRepository extends JpaRepository<BudgetRevision, Integer> {
    List<BudgetRevision> findByBudgetIdOrderByChangedAtDesc(Integer budgetId);
}
