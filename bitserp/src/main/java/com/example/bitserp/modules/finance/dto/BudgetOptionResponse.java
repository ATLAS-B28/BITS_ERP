package com.example.bitserp.modules.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class BudgetOptionResponse {
    private Integer id;
    private String name;
    private String categoryName;
    private BigDecimal availableAmount;
    private LocalDate periodStart;
    private LocalDate periodEnd;
}
