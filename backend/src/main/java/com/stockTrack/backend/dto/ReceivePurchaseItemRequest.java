package com.stockTrack.backend.dto;

import java.time.LocalDate;

public record ReceivePurchaseItemRequest(
        Long purchaseOrderItemId,
        String batchNumber,
        LocalDate manufacturingDate,
        LocalDate expiryDate
) {}
