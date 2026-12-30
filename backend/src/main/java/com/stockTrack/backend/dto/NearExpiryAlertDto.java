package com.stockTrack.backend.dto;

// expiry alert row

import java.time.LocalDate;

public record NearExpiryAlertDto(
        Long stockId,
        String batchNumber,
        LocalDate expiryDate,
        Integer quantity,
        Long productId,
        String productName,
        String productSku,
        Long warehouseId,
        String warehouseName,
        long daysUntilExpiry
) {}
