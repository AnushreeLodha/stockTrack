package com.stockTrack.backend.repository;

// batch queries

import com.stockTrack.backend.entity.ProductBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {

    boolean existsByProductIdAndBatchNumberIgnoreCase(Long productId, String batchNumber);

    @Query("""
            SELECT b FROM ProductBatch b
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(b.batchNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(b.product.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(b.product.sku) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:productId IS NULL OR b.product.id = :productId)
              AND (:expiryStatus IS NULL OR :expiryStatus = ''
                   OR (:expiryStatus = 'EXPIRED' AND b.expiryDate IS NOT NULL AND b.expiryDate < :today)
                   OR (:expiryStatus = 'NEAR_EXPIRY' AND b.expiryDate IS NOT NULL AND b.expiryDate >= :today AND b.expiryDate <= :cutoff)
                   OR (:expiryStatus = 'VALID' AND (b.expiryDate IS NULL OR b.expiryDate > :cutoff)))
            """)
    Page<ProductBatch> search(
            @Param("search") String search,
            @Param("productId") Long productId,
            @Param("expiryStatus") String expiryStatus,
            @Param("today") LocalDate today,
            @Param("cutoff") LocalDate cutoff,
            Pageable pageable
    );
}
