package com.example.bitserp.modules.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class FinanceSummaryResponse {
    private String period;
    private BigDecimal totalRevenue;      // sales revenue, before GST
    private BigDecimal totalPurchases;    // purchases, before GST
    private BigDecimal grossProfit;
    private BigDecimal gstOutput;
    private BigDecimal gstInput;
    private BigDecimal gstPayable;        // output - input
    private BigDecimal tdsDeducted;
    private BigDecimal budgetAllocated;   // procurement only
    private BigDecimal budgetSpent;
    private BigDecimal budgetCommitted;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal netBalance;
}
