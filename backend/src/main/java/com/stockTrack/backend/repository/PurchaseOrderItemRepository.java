package com.stockTrack.backend.repository;

// purchase item queries

import com.stockTrack.backend.entity.PurchaseOrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {

    List<PurchaseOrderItem> findByPurchaseOrderId(Long purchaseOrderId);

    @Query("""
            SELECT i FROM PurchaseOrderItem i
            WHERE (:purchaseOrderId IS NULL OR i.purchaseOrder.id = :purchaseOrderId)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(i.product.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(i.product.sku) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR CAST(i.purchaseOrder.id AS string) LIKE CONCAT('%', :search, '%'))
            """)
    Page<PurchaseOrderItem> search(
            @Param("search") String search,
            @Param("purchaseOrderId") Long purchaseOrderId,
            Pageable pageable
    );
}
