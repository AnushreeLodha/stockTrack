package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.ProductRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import com.stockTrack.backend.repository.ProductBatchRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockMovementService {

    @Autowired
    private StockMovementRepository movementRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ProductBatchRepository batchRepository;

    public StockMovement addMovement(StockMovement movement) {

        Long productId = movement.getProduct().getId();
        Long warehouseId = movement.getWarehouse().getId();

        movement.setProduct(productRepository.findById(productId).orElse(null));
        movement.setWarehouse(warehouseRepository.findById(warehouseId).orElse(null));

        if (movement.getBatch() != null) {
            Long batchId = movement.getBatch().getId();
            movement.setBatch(batchRepository.findById(batchId).orElse(null));
        }

        if (movement.getMovementDate() == null) {
            movement.setMovementDate(java.time.LocalDateTime.now());
        }

        return movementRepository.save(movement);
    }

    public List<StockMovement> getAllMovements() {
        return movementRepository.findAll();
    }

    public StockMovement getMovementById(Long id) {
        return movementRepository.findById(id).orElse(null);
    }

    public void deleteMovement(Long id) {
        movementRepository.deleteById(id);
    }
}