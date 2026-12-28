package com.stockTrack.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.stockTrack.backend.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

}