package com.stockTrack.backend.repository;

import com.stockTrack.backend.entity.WarehouseStock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseStockRepository extends JpaRepository<WarehouseStock, Long> {
}