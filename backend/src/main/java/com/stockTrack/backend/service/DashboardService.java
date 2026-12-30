package com.stockTrack.backend.service;

// admin and staff dashboards

import com.stockTrack.backend.dto.DashboardResponse;
import com.stockTrack.backend.dto.LowStockAlertDto;
import com.stockTrack.backend.dto.NearExpiryAlertDto;
import com.stockTrack.backend.dto.OrderSummaryDto;
import com.stockTrack.backend.dto.StaffDashboardResponse;
import com.stockTrack.backend.dto.WarehouseQuantitySummaryDto;
import com.stockTrack.backend.dto.WarehouseStockSummaryDto;
import com.stockTrack.backend.entity.PurchaseOrderStatus;
import com.stockTrack.backend.entity.SalesOrderStatus;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.repository.ProductRepository;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import com.stockTrack.backend.repository.SalesOrderRepository;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.SupplierRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseStockRepository stockRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final StockMovementRepository movementRepository;
    private final AlertService alertService;

    public DashboardResponse getDashboardData() {
        LocalDate today = LocalDate.now();

        long totalProducts = productRepository.count();
        long totalSuppliers = supplierRepository.count();
        long totalWarehouses = warehouseRepository.count();

        long availableStock = safeLong(stockRepository.sumAvailableStock(today));
        long expiredStock = safeLong(stockRepository.sumExpiredStock(today));
        BigDecimal inventoryValue = safeDecimal(stockRepository.sumInventoryValue(today));

        List<WarehouseStockSummaryDto> warehouseStock = new ArrayList<>();
        for (Object[] row : stockRepository.findWarehouseStockSummary(today)) {
            warehouseStock.add(new WarehouseStockSummaryDto(
                    ((Number) row[0]).longValue(),
                    (String) row[1],
                    safeLong(row[2]),
                    safeDecimal(row[3])
            ));
        }

        long purchasePending = purchaseOrderRepository.countByStatus(PurchaseOrderStatus.PENDING);
        long purchaseReceived = purchaseOrderRepository.countByStatus(PurchaseOrderStatus.RECEIVED);
        OrderSummaryDto purchaseSummary = new OrderSummaryDto(
                purchasePending + purchaseReceived,
                purchasePending,
                purchaseReceived,
                safeDecimal(purchaseOrderRepository.sumTotalPurchaseValue())
        );

        long salesPending = salesOrderRepository.countByStatus(SalesOrderStatus.PENDING);
        long salesCompleted = salesOrderRepository.countByStatus(SalesOrderStatus.COMPLETED);
        OrderSummaryDto salesSummary = new OrderSummaryDto(
                salesPending + salesCompleted,
                salesPending,
                salesCompleted,
                safeDecimal(salesOrderRepository.sumSalesValueByStatus(SalesOrderStatus.COMPLETED))
        );

        List<LowStockAlertDto> lowStockProducts = alertService.getLowStockAlerts();
        List<NearExpiryAlertDto> nearExpiryBatches = alertService.getNearExpiryAlerts(30);
        List<StockMovement> recentMovements = movementRepository.findTop10ByOrderByMovementDateDescIdDesc();

        return new DashboardResponse(
                totalProducts,
                availableStock,
                expiredStock,
                totalSuppliers,
                totalWarehouses,
                inventoryValue,
                warehouseStock,
                purchaseSummary,
                salesSummary,
                lowStockProducts,
                nearExpiryBatches,
                recentMovements
        );
    }

    public StaffDashboardResponse getStaffDashboardData() {
        LocalDate today = LocalDate.now();

        long availableStock = safeLong(stockRepository.sumAvailableStock(today));
        long expiredStock = safeLong(stockRepository.sumExpiredStock(today));
        long pendingPurchaseOrders = purchaseOrderRepository.countByStatus(PurchaseOrderStatus.PENDING);
        long pendingSalesOrders = salesOrderRepository.countByStatus(SalesOrderStatus.PENDING);

        List<WarehouseQuantitySummaryDto> warehouseStock = new ArrayList<>();
        for (Object[] row : stockRepository.findWarehouseStockSummary(today)) {
            warehouseStock.add(new WarehouseQuantitySummaryDto(
                    ((Number) row[0]).longValue(),
                    (String) row[1],
                    safeLong(row[2])
            ));
        }

        List<LowStockAlertDto> lowStockProducts = alertService.getLowStockAlerts();
        List<NearExpiryAlertDto> nearExpiryBatches = alertService.getNearExpiryAlerts(30);
        List<StockMovement> recentMovements = movementRepository.findTop10ByOrderByMovementDateDescIdDesc();

        return new StaffDashboardResponse(
                availableStock,
                expiredStock,
                pendingPurchaseOrders,
                pendingSalesOrders,
                warehouseStock,
                lowStockProducts,
                nearExpiryBatches,
                recentMovements
        );
    }

    private long safeLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private BigDecimal safeDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        return BigDecimal.valueOf(((Number) value).doubleValue());
    }
}
