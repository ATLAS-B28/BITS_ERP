package com.example.bitserp.modules.finance.service;

import com.example.bitserp.modules.finance.dto.BudgetOptionResponse;
import com.example.bitserp.modules.finance.dto.BudgetRequest;
import com.example.bitserp.modules.finance.dto.BudgetResponse;
import com.example.bitserp.modules.finance.dto.BudgetStatusResponse;
import com.example.bitserp.modules.finance.entity.Budget;
import com.example.bitserp.modules.finance.entity.BudgetRevision;
import com.example.bitserp.modules.finance.entity.BudgetUtilization;
import com.example.bitserp.modules.finance.entity.ExpenseCategory;
import com.example.bitserp.modules.finance.repository.BudgetRepository;
import com.example.bitserp.modules.finance.repository.BudgetRevisionRepository;
import com.example.bitserp.modules.finance.repository.BudgetUtilizationRepository;
import com.example.bitserp.modules.finance.repository.ExpenseCategoryRepository;
import com.example.bitserp.modules.procurement.repository.PurchaseOrderRepository;
import com.example.bitserp.shared.entity.User;
import com.example.bitserp.shared.exception.ResourceNotException;
import com.example.bitserp.shared.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final BudgetUtilizationRepository utilizationRepository;
    private final BudgetRevisionRepository revisionRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final UserRepository userRepository;

    @Transactional
    public BudgetResponse createBudget(BudgetRequest r, String email) {
        if (!r.getPeriodEnd().isAfter(r.getPeriodStart())) {
            throw new IllegalArgumentException("Period end must be after period start");
        }
        User creator = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotException("User not found"));

        Budget b = new Budget();
        b.setName(r.getName());
        b.setModule(r.getModule());
        b.setAllocatedAmount(r.getAllocatedAmount());
        b.setSpentAmount(BigDecimal.ZERO);
        b.setPeriodStart(r.getPeriodStart());
        b.setPeriodEnd(r.getPeriodEnd());
        b.setStatus("DRAFT");
        b.setCreatedBy(creator);

        if (r.getCategoryId() != null) {
            ExpenseCategory c = categoryRepository.findById(r.getCategoryId())
                    .orElseThrow(() -> new ResourceNotException("Category not found"));
            if (!c.getModule().equalsIgnoreCase(r.getModule())) {
                throw new IllegalArgumentException("Category does not belong to module " + r.getModule());
            }
            b.setCategory(c);
        }
        return toResponse(budgetRepository.save(b));
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets() {
        return budgetRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgetsByModule(String module) {
        return budgetRepository.findByModule(module.toUpperCase()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BudgetOptionResponse> getUsable(String module) {
        return budgetRepository.findUsable(module.toUpperCase(), LocalDate.now()).stream()
                .map(b -> new BudgetOptionResponse(
                        b.getId(), b.getName(),
                        b.getCategory() != null ? b.getCategory().getName() : null,
                        availableOf(b), b.getPeriodStart(), b.getPeriodEnd()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Budget> findDefaultBudget(String module, LocalDate date) {
        return budgetRepository.findUsable(module, date).stream()
                .filter(b -> availableOf(b).signum() > 0)
                .findFirst();
    }

    @Transactional
    public BudgetResponse approveBudget(Integer id, String email) {
        Budget b = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotException("Budget not found"));
        if (!"DRAFT".equals(b.getStatus())) {
            throw new IllegalStateException("Only DRAFT budgets can be approved");
        }
        User approver = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotException("User not found"));
        boolean admin = "ADMIN".equals(approver.getRole().getName());
        if (!admin && b.getCreatedBy() != null && b.getCreatedBy().getId().equals(approver.getId())) {
            throw new IllegalStateException("You cannot approve a budget you created");
        }
        b.setStatus("ACTIVE");
        b.setApprovedBy(approver);
        return toResponse(budgetRepository.save(b));
    }

    @Transactional
    public BudgetResponse closeBudget(Integer id) {
        Budget b = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotException("Budget not found"));
        if ("CLOSED".equals(b.getStatus())) throw new IllegalStateException("Budget is already closed");
        b.setStatus("CLOSED");
        return toResponse(budgetRepository.save(b));
    }

    @Transactional
    public BudgetResponse adjustBudget(Integer id, BigDecimal newAmount, String reason, String email) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Reason is required");
        if (newAmount == null || newAmount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        Budget b = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotException("Budget not found"));
        if (!List.of("ACTIVE", "EXCEEDED").contains(b.getStatus())) {
            throw new IllegalStateException("Only ACTIVE or EXCEEDED budgets can be adjusted");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotException("User not found"));

        BudgetRevision rev = new BudgetRevision();
        rev.setBudgetId(b.getId());
        rev.setOldAmount(b.getAllocatedAmount());
        rev.setNewAmount(newAmount);
        rev.setReason(reason);
        rev.setChangedBy(user.getId());
        revisionRepository.save(rev);

        b.setAllocatedAmount(newAmount);
        b.setStatus(b.getSpentAmount().compareTo(newAmount) > 0 ? "EXCEEDED" : "ACTIVE");
        return toResponse(budgetRepository.save(b));
    }

    // ── used by procurement ─────────────────────────────

    @Transactional(readOnly = true)
    public Budget requireUsable(Integer budgetId, LocalDate date) {
        if (budgetId == null) throw new IllegalArgumentException("Select a budget for this PO");
        Budget b = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotException("Budget not found"));
        if (!"PROCUREMENT".equals(b.getModule())) {
            throw new IllegalArgumentException("Budget '" + b.getName() + "' is not a procurement budget");
        }
        switch (b.getStatus()) {
            case "DRAFT" -> throw new IllegalStateException("Budget '" + b.getName() + "' is not approved yet");
            case "CLOSED" -> throw new IllegalStateException("Budget '" + b.getName() + "' is closed");
            case "EXCEEDED" -> throw new IllegalStateException(
                    "Budget '" + b.getName() + "' is exceeded. Ask finance to adjust it");
            default -> { }
        }
        if (date.isBefore(b.getPeriodStart()) || date.isAfter(b.getPeriodEnd())) {
            throw new IllegalStateException("Budget '" + b.getName() + "' does not cover " + date);
        }
        return b;
    }

    @Transactional(readOnly = true)
    public void checkAvailable(Integer budgetId, BigDecimal cost, LocalDate date) {
        Budget b = requireUsable(budgetId, date);
        BigDecimal available = availableOf(b);
        if (cost.compareTo(available) > 0) {
            throw new IllegalArgumentException(
                    "Exceeds budget '" + b.getName() + "'. Available: " + available);
        }
    }

    @Transactional
    public void recordSpend(Integer budgetId, BigDecimal cost, LocalDate receivedOn, UUID poId) {
        Budget b = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotException("Budget not found"));
        b.setSpentAmount(b.getSpentAmount().add(cost));
        if (b.getSpentAmount().compareTo(b.getAllocatedAmount()) > 0) b.setStatus("EXCEEDED");
        budgetRepository.save(b);

        BudgetUtilization u = new BudgetUtilization();
        u.setBudget(b);
        u.setReferenceType("purchase_order");
        u.setReferenceId(poId);
        u.setAmount(cost);
        if (receivedOn.isBefore(b.getPeriodStart()) || receivedOn.isAfter(b.getPeriodEnd())) {
            u.setNote("Received outside budget period");
        }
        utilizationRepository.save(u);
    }

    @Transactional(readOnly = true)
    public void checkStillCovered(Integer budgetId, LocalDate date) {
        Budget b = requireUsable(budgetId, date);
        if(availableOf(b).signum() < 0) {
            throw new IllegalArgumentException("Budget '" + b.getName() + "' is not approved yet");
        }
    }

    // ── helpers ─────────────────────────────────────────

    private BigDecimal availableOf(Budget b) {
        return b.getAllocatedAmount().subtract(b.getSpentAmount())
                .subtract(purchaseOrderRepository.sumCommitted(b.getId()));
    }

    private BudgetResponse toResponse(Budget b) {
        BigDecimal committed = purchaseOrderRepository.sumCommitted(b.getId());
        BigDecimal available = b.getAllocatedAmount().subtract(b.getSpentAmount()).subtract(committed);
        return new BudgetResponse(
                b.getId(), b.getName(), b.getModule(),
                b.getCategory() != null ? b.getCategory().getId() : null,
                b.getCategory() != null ? b.getCategory().getName() : null,
                b.getAllocatedAmount(), b.getSpentAmount(), committed,
                available,
                b.getPeriodStart(), b.getPeriodEnd(), b.getStatus());
    }
}