package com.stockTrack.backend.service;

// stock read logic

import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WarehouseStockService {

    private final WarehouseStockRepository stockRepository;

    public Page<WarehouseStock> getStock(
            String search,
            Long warehouseId,
            Long productId,
            boolean inStockOnly,
            Pageable pageable
    ) {
        return stockRepository.search(search, warehouseId, productId, inStockOnly, pageable);
    }

    public WarehouseStock getStockById(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse stock record not found: " + id));
    }
}
