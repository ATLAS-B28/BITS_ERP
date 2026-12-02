package com.example.bitserp.modules.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class BudgetResponse {
    private Integer id;
    private String name;
    private String module;
    private Integer categoryId;
    private String categoryName;
    private BigDecimal allocatedAmount;
    private BigDecimal spentAmount;
    private BigDecimal committedAmount;
    private BigDecimal availableAmount;
  //  private BigDecimal remainingAmount;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String status;
}
