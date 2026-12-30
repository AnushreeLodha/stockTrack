package com.stockTrack.backend.dto;

// warehouse qty row

public record WarehouseQuantitySummaryDto(
        Long warehouseId,
        String warehouseName,
        Long totalQuantity
) {}
