package com.stockTrack.backend.dto;

// optional batch info

import java.time.LocalDate;

public record ReceivePurchaseItemRequest(
        Long purchaseOrderItemId,
        String batchNumber,
        LocalDate manufacturingDate,
        LocalDate expiryDate
) {}
