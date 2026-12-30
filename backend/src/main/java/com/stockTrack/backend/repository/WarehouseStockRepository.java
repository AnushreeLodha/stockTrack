package com.stockTrack.backend.repository;

import com.stockTrack.backend.entity.WarehouseStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WarehouseStockRepository extends JpaRepository<WarehouseStock, Long> {

    Optional<WarehouseStock> findByWarehouseIdAndBatchId(Long warehouseId, Long batchId);

    // FEFO order: dated non-expired batches first, null-expiry items last
    @Query("""
            SELECT ws FROM WarehouseStock ws
            WHERE ws.batch.product.id = :productId
              AND ws.warehouse.id = :warehouseId
              AND ws.quantity > 0
              AND (ws.batch.expiryDate IS NULL OR ws.batch.expiryDate >= :today)
            ORDER BY CASE WHEN ws.batch.expiryDate IS NULL THEN 1 ELSE 0 END,
                     ws.batch.expiryDate ASC,
                     ws.id ASC
            """)
    List<WarehouseStock> findAvailableForFefo(
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId,
            @Param("today") LocalDate today
    );

    @Query("""
            SELECT ws FROM WarehouseStock ws
            WHERE ws.quantity > 0
              AND ws.batch.expiryDate IS NOT NULL
              AND ws.batch.expiryDate BETWEEN :startDate AND :endDate
            ORDER BY ws.batch.expiryDate ASC
            """)
    List<WarehouseStock> findNearExpiry(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT ws FROM WarehouseStock ws
            WHERE ws.quantity > 0
              AND ws.batch.expiryDate IS NOT NULL
              AND ws.batch.expiryDate < :today
            ORDER BY ws.batch.expiryDate ASC
            """)
    List<WarehouseStock> findExpired(@Param("today") LocalDate today);

    @Query("""
            SELECT COALESCE(SUM(ws.quantity), 0)
            FROM WarehouseStock ws
            WHERE ws.batch.expiryDate IS NULL OR ws.batch.expiryDate >= :today
            """)
    Long sumAvailableStock(@Param("today") LocalDate today);

    @Query("""
            SELECT COALESCE(SUM(ws.quantity), 0)
            FROM WarehouseStock ws
            WHERE ws.batch.expiryDate IS NOT NULL AND ws.batch.expiryDate < :today
            """)
    Long sumExpiredStock(@Param("today") LocalDate today);

    @Query("""
            SELECT COALESCE(SUM(ws.quantity * ws.batch.purchasePrice), 0)
            FROM WarehouseStock ws
            WHERE ws.batch.expiryDate IS NULL OR ws.batch.expiryDate >= :today
            """)
    BigDecimal sumInventoryValue(@Param("today") LocalDate today);

    @Query("""
            SELECT w.id,
                   w.name,
                   COALESCE(SUM(CASE WHEN (b.expiryDate IS NULL OR b.expiryDate >= :today) THEN ws.quantity ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN (b.expiryDate IS NULL OR b.expiryDate >= :today) THEN ws.quantity * b.purchasePrice ELSE 0 END), 0)
            FROM Warehouse w
            LEFT JOIN WarehouseStock ws ON ws.warehouse = w
            LEFT JOIN ws.batch b
            GROUP BY w.id, w.name
            ORDER BY w.name ASC
            """)
    List<Object[]> findWarehouseStockSummary(@Param("today") LocalDate today);

    // only counts non-expired stock so low-stock matches available stock on dashboard
    @Query("""
            SELECT p,
                   COALESCE(SUM(CASE WHEN (b.expiryDate IS NULL OR b.expiryDate >= :today) THEN ws.quantity ELSE 0 END), 0)
            FROM Product p
            LEFT JOIN ProductBatch b ON b.product = p
            LEFT JOIN WarehouseStock ws ON ws.batch = b
            GROUP BY p
            HAVING COALESCE(SUM(CASE WHEN (b.expiryDate IS NULL OR b.expiryDate >= :today) THEN ws.quantity ELSE 0 END), 0) < p.reorderLevel
            ORDER BY p.name ASC
            """)
    List<Object[]> findLowStockProducts(@Param("today") LocalDate today);

    @Query("""
            SELECT ws FROM WarehouseStock ws
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(ws.batch.product.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(ws.batch.product.sku) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(ws.batch.batchNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(ws.warehouse.name) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:warehouseId IS NULL OR ws.warehouse.id = :warehouseId)
              AND (:productId IS NULL OR ws.batch.product.id = :productId)
              AND (:inStockOnly = false OR ws.quantity > 0)
            """)
    Page<WarehouseStock> search(
            @Param("search") String search,
            @Param("warehouseId") Long warehouseId,
            @Param("productId") Long productId,
            @Param("inStockOnly") boolean inStockOnly,
            Pageable pageable
    );
}
