package com.stockTrack.backend.dto;

// staff dashboard payload

import com.stockTrack.backend.entity.StockMovement;

import java.util.List;

public record StaffDashboardResponse(
        long availableStock,
        long expiredStock,
        long pendingPurchaseOrders,
        long pendingSalesOrders,
        List<WarehouseQuantitySummaryDto> warehouseStock,
        List<LowStockAlertDto> lowStockProducts,
        List<NearExpiryAlertDto> nearExpiryBatches,
        List<StockMovement> recentMovements
) {}
