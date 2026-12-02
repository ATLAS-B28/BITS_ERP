package com.example.bitserp.modules.procurement.repository;

import com.example.bitserp.modules.procurement.entity.PurchaseOrder;
import com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);
    List<PurchaseOrder> findByVendorId(UUID vendorId);
    List<PurchaseOrder> findByRaisedById(UUID userId);
    @Query("select coalesce(sum(coalesce(p.subtotal, p.totalAmount) + coalesce(p.taxTotal, 0)), 0) " +
            "from PurchaseOrder p where p.budget.id = :budgetId and p.status in (" +
            "com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.SUBMITTED, " +
            "com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.APPROVED)")
    BigDecimal sumCommitted(@Param("budgetId") Integer budgetId);
    @Query("SELECT COALESCE(SUM(COALESCE(p.tdsAmount,0)),0) FROM PurchaseOrder p " +
            "WHERE p.status = com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.RECEIVED " +
            "AND p.receivedAt >= :from AND p.receivedAt < :to")
    BigDecimal sumTdsReceived(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    @Query("SELECT COALESCE(SUM(COALESCE(p.subtotal, p.totalAmount) + COALESCE(p.taxTotal,0)),0) " +
            "FROM PurchaseOrder p WHERE p.status IN (" +
            "com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.SUBMITTED, " +
            "com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus.APPROVED)")
    BigDecimal sumAllCommitted();
}
