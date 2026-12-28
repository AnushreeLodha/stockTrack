package com.stockTrack.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.stockTrack.backend.entity.Warehouse;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

}