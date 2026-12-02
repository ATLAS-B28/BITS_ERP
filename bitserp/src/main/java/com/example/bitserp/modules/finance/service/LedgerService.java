package com.example.bitserp.modules.finance.service;

import com.example.bitserp.modules.finance.dto.FinanceSummaryResponse;
import com.example.bitserp.modules.finance.dto.LedgerEntryResponse;
import com.example.bitserp.modules.finance.entity.Budget;
import com.example.bitserp.modules.finance.entity.LedgerEntry;
import com.example.bitserp.modules.finance.repository.BudgetRepository;
import com.example.bitserp.modules.finance.repository.LedgerEntryRepository;
import com.example.bitserp.modules.procurement.repository.PurchaseOrderRepository;
import com.example.bitserp.modules.sales.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final BudgetRepository budgetRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public void recordDebit(BigDecimal amount, String referenceType, UUID referenceId, String description) {
        LedgerEntry entry = new LedgerEntry();
        entry.setType("DEBIT");
        entry.setAmount(amount);
        entry.setReferenceType(referenceType);
        entry.setReferenceId(referenceId);
        entry.setDescription(description);
        ledgerEntryRepository.save(entry);
    }

    public void recordCredit(BigDecimal amount, String referenceType, UUID referenceId, String description) {
        LedgerEntry entry = new LedgerEntry();
        entry.setType("CREDIT");
        entry.setAmount(amount);
        entry.setReferenceType(referenceType);
        entry.setReferenceId(referenceId);
        entry.setDescription(description);
        ledgerEntryRepository.save(entry);
    }

    public void record(String type, String account, BigDecimal amount, String refType, UUID refId, String dec) {
        if(amount == null || amount.signum() == 0) return;
        LedgerEntry e = new LedgerEntry();
        e.setType(type);
        e.setAccount(account);
        e.setAmount(amount);
        e.setReferenceType(refType);
        e.setReferenceId(refId);
        e.setDescription(dec);
        ledgerEntryRepository.save(e);
    }
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getAllEntries() {
        return ledgerEntryRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getByType(String type) {
        return ledgerEntryRepository.findByType(type)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FinanceSummaryResponse getSummary(YearMonth ym) {
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        OffsetDateTime from = ym.atDay(1).atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime to = ym.plusMonths(1).atDay(1).atStartOfDay(zone).toOffsetDateTime();

        BigDecimal revenue = ledgerEntryRepository.sumByAccount("SALES_REVENUE", from, to);
        BigDecimal purchases = ledgerEntryRepository.sumByAccount("PURCHASES", from, to);
        BigDecimal gstOut = ledgerEntryRepository.sumByAccount("GST_OUTPUT", from, to);
        BigDecimal gstIn = ledgerEntryRepository.sumByAccount("GST_INPUT", from, to);
        BigDecimal debits = ledgerEntryRepository.sumByType("DEBIT", from, to);
        BigDecimal credits = ledgerEntryRepository.sumByType("CREDIT", from, to);

//        BigDecimal totalDebits = ledgerEntryRepository.findTotalDebits();
//        BigDecimal totalCredits = ledgerEntryRepository.findTotalCredits();
//        BigDecimal netBalance = totalCredits.subtract(totalDebits);
//        BigDecimal totalRevenue = salesOrderRepository.getTotalAmount();
//        BigDecimal totalAllocated = budgetRepository.findAll().stream()
//                .map(Budget::getAllocatedAmount)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//        BigDecimal totalSpent = budgetRepository.findAll().stream()
//                .map(Budget::getSpentAmount)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new FinanceSummaryResponse(
                ym.toString(),
                revenue, purchases, revenue.subtract(purchases),
                gstOut, gstIn, gstOut.subtract(gstIn),
                purchaseOrderRepository.sumTdsReceived(from, to),
                budgetRepository.sumProcurementAllocated(),
                budgetRepository.sumProcurementSpent(),
                purchaseOrderRepository.sumAllCommitted(),
                debits, credits, credits.subtract(debits)
        );
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(), entry.getType(), entry.getAmount(),
                entry.getDescription(), entry.getReferenceType(),
                entry.getReferenceId(), entry.getCreatedAt()
        );
    }
}
