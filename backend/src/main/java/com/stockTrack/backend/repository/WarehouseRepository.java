package com.stockTrack.backend.repository;

// warehouse queries

import com.stockTrack.backend.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    @Query("""
            SELECT w FROM Warehouse w
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(w.location) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(w.contactPerson, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Warehouse> search(@Param("search") String search, Pageable pageable);
}
