package com.example.bitserp.modules.finance.controller;

import com.example.bitserp.modules.finance.dto.BudgetOptionResponse;
import com.example.bitserp.modules.finance.dto.BudgetRequest;
import com.example.bitserp.modules.finance.dto.BudgetResponse;
import com.example.bitserp.modules.finance.dto.BudgetStatusResponse;
import com.example.bitserp.modules.finance.service.BudgetService;
import com.example.bitserp.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping("/budgets")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER')")
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @Valid @RequestBody BudgetRequest request,
            @AuthenticationPrincipal String email
            ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.createBudget(request, email)));
    }

    @GetMapping("/budgets")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER','FIN_EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getAllBudgets()));
    }

    @PatchMapping("/budgets/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER')")
    public ResponseEntity<ApiResponse<BudgetResponse>> approveBudget(
            @PathVariable Integer id,
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.approveBudget(id, email)));
    }

    @PatchMapping("/budgets/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER')")
    public ResponseEntity<ApiResponse<BudgetResponse>> closeBudget(
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.closeBudget(id)));
    }

    @GetMapping("/budgets")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER','FIN_EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getBudgets() {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getAllBudgets()));
    }

    @GetMapping("/budgets/module/{module}")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER','FIN_EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getBudgetsByModule(
            @PathVariable String module
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getBudgetsByModule(module)));
    }

    @GetMapping("/budgets/available")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER','FIN_EMPLOYEE','PROC_MANAGER','PROC_EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<BudgetOptionResponse>>> available(
            @RequestParam(defaultValue = "PROCUREMENT") String module
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getUsable(module)));
    }

    @PatchMapping("/budgets/{id}/adjust")
    @PreAuthorize("hasAnyRole('ADMIN','FIN_MANAGER')")
    public ResponseEntity<ApiResponse<BudgetResponse>> adjust(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal String email
            ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.adjustBudget(
                id, new BigDecimal(body.get("allocatedAmount")), body.get("reason"), email
        )));
    }
}
