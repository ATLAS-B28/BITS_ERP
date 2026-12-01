package com.example.bitserp.modules.procurement.dto;

import com.example.bitserp.modules.procurement.entity.PurchaseOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class PurchaseOrderResponse {
    private UUID id;
    private String vendorName;
    private PurchaseOrderStatus status;
    private BigDecimal subtotal;
    private BigDecimal totalAmount;
    private BigDecimal grandTotal;
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal tdsAmount;
    private BigDecimal taxTotal;
    private String currency;
    private BigDecimal exchangeRate;
    private Boolean isInterstate;
    private String tdsCategory;
    private String cancellationReason;
    private Integer budgetId;
    private String BudgetName;
    private String raisedBy;
    private String approvedBy;
    private List<PurchaseOrderItemResponse> items;
    private OffsetDateTime createdAt;
};
