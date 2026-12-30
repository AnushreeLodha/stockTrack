package com.stockTrack.backend.repository;

// sales item queries

import com.stockTrack.backend.entity.SalesOrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SalesOrderItemRepository extends JpaRepository<SalesOrderItem, Long> {

    List<SalesOrderItem> findBySalesOrderId(Long salesOrderId);

    @Query("""
            SELECT i FROM SalesOrderItem i
            WHERE (:salesOrderId IS NULL OR i.salesOrder.id = :salesOrderId)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(i.product.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(i.product.sku) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR CAST(i.salesOrder.id AS string) LIKE CONCAT('%', :search, '%'))
            """)
    Page<SalesOrderItem> search(
            @Param("search") String search,
            @Param("salesOrderId") Long salesOrderId,
            Pageable pageable
    );
}
