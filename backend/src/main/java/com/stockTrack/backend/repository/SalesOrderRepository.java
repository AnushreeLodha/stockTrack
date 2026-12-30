package com.stockTrack.backend.repository;

// sales order queries

import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.entity.SalesOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    long countByStatus(SalesOrderStatus status);

    @Query("""
            SELECT COALESCE(SUM(i.quantity * i.sellingPrice), 0)
            FROM SalesOrderItem i
            WHERE i.salesOrder.status = :status
            """)
    BigDecimal sumSalesValueByStatus(@Param("status") SalesOrderStatus status);

    @Query("""
            SELECT so FROM SalesOrder so
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(so.customerName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(so.warehouse.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR CAST(so.id AS string) LIKE CONCAT('%', :search, '%'))
              AND (:status IS NULL OR so.status = :status)
              AND (:warehouseId IS NULL OR so.warehouse.id = :warehouseId)
              AND (:startDate IS NULL OR so.orderDate >= :startDate)
              AND (:endDate IS NULL OR so.orderDate <= :endDate)
            """)
    Page<SalesOrder> search(
            @Param("search") String search,
            @Param("status") SalesOrderStatus status,
            @Param("warehouseId") Long warehouseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );
}
