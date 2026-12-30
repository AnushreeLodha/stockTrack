package com.stockTrack.backend.dto;

// admin dashboard payload

import com.stockTrack.backend.entity.StockMovement;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long totalProducts,
        long availableStock,
        long expiredStock,
        long totalSuppliers,
        long totalWarehouses,
        BigDecimal inventoryValue,
        List<WarehouseStockSummaryDto> warehouseStock,
        OrderSummaryDto purchaseSummary,
        OrderSummaryDto salesSummary,
        List<LowStockAlertDto> lowStockProducts,
        List<NearExpiryAlertDto> nearExpiryBatches,
        List<StockMovement> recentMovements
) {}
