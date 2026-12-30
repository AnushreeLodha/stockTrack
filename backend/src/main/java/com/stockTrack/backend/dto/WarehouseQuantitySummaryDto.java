package com.stockTrack.backend.dto;

public record WarehouseQuantitySummaryDto(
        Long warehouseId,
        String warehouseName,
        Long totalQuantity
) {}
