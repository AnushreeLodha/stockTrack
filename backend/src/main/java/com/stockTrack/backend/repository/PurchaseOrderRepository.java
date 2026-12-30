package com.stockTrack.backend.repository;

// purchase order queries

import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.entity.PurchaseOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    long countByStatus(PurchaseOrderStatus status);

    @Query("""
            SELECT COALESCE(SUM(i.quantity * i.unitPrice), 0)
            FROM PurchaseOrderItem i
            """)
    BigDecimal sumTotalPurchaseValue();

    @Query("""
            SELECT po FROM PurchaseOrder po
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(po.supplier.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(po.warehouse.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR CAST(po.id AS string) LIKE CONCAT('%', :search, '%'))
              AND (:status IS NULL OR po.status = :status)
              AND (:supplierId IS NULL OR po.supplier.id = :supplierId)
              AND (:warehouseId IS NULL OR po.warehouse.id = :warehouseId)
              AND (:startDate IS NULL OR po.orderDate >= :startDate)
              AND (:endDate IS NULL OR po.orderDate <= :endDate)
            """)
    Page<PurchaseOrder> search(
            @Param("search") String search,
            @Param("status") PurchaseOrderStatus status,
            @Param("supplierId") Long supplierId,
            @Param("warehouseId") Long warehouseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );
}
