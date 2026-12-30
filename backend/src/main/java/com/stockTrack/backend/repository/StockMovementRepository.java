package com.stockTrack.backend.repository;

// ledger queries

import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findTop10ByOrderByMovementDateDescIdDesc();

    @Query("""
            SELECT m FROM StockMovement m
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(m.product.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(m.warehouse.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(m.reason, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(m.batch.batchNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:warehouseId IS NULL OR m.warehouse.id = :warehouseId)
              AND (:productId IS NULL OR m.product.id = :productId)
              AND (:movementType IS NULL OR m.movementType = :movementType)
              AND (:startDate IS NULL OR m.movementDate >= :startDate)
              AND (:endDate IS NULL OR m.movementDate <= :endDate)
            """)
    Page<StockMovement> search(
            @Param("search") String search,
            @Param("warehouseId") Long warehouseId,
            @Param("productId") Long productId,
            @Param("movementType") MovementType movementType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
