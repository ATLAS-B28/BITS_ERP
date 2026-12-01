package com.example.bitserp.modules.procurement.repository;

import com.example.bitserp.modules.procurement.entity.PurchaseOrder;
import com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);
    List<PurchaseOrder> findByVendorId(UUID vendorId);
    List<PurchaseOrder> findByRaisedById(UUID userId);
    @Query("SELECT COALESCE(SUM(COALESCE(p.subtotal, p.totalAmount) + COALESCE(p.taxTotal, 0)), 0)" +
            " FROM PurchaseOrder p WHERE p.budget.id = :budgetId " +
            "AND p.status = com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.APPROVED")
    BigDecimal sumCommitted(@Param("budgetId") Integer budgetId);
}
