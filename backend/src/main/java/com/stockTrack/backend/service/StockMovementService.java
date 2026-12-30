package com.stockTrack.backend.service;

// ledger read logic

import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository movementRepository;

    public Page<StockMovement> getMovements(
            String search,
            Long warehouseId,
            Long productId,
            MovementType movementType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        return movementRepository.search(search, warehouseId, productId, movementType, start, end, pageable);
    }

    public StockMovement getMovementById(Long id) {
        return movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock movement not found: " + id));
    }
}
