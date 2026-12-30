package com.stockTrack.backend.dto;

// warehouse stock summary

import java.math.BigDecimal;

public record WarehouseStockSummaryDto(
        Long warehouseId,
        String warehouseName,
        Long totalQuantity,
        BigDecimal totalValue
) {}
