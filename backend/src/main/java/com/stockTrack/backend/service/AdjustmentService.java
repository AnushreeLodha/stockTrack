package com.stockTrack.backend.service;

import com.stockTrack.backend.config.CurrentUserProvider;
import com.stockTrack.backend.dto.StockAdjustmentRequest;
import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.InsufficientStockException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdjustmentService {

    private final WarehouseStockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public WarehouseStock adjustStock(StockAdjustmentRequest request) {
        WarehouseStock stock = stockRepository.findById(request.getStockId())
                .orElseThrow(() -> new ResourceNotFoundException("Stock record not found: " + request.getStockId()));

        String type = request.getType().trim().toUpperCase();
        String reason = request.getReason().trim();
        int quantity = request.getQuantity();

        MovementType movementType;
        if ("INCREASE".equals(type)) {
            stock.setQuantity(stock.getQuantity() + quantity);
            movementType = MovementType.ADJUSTMENT_IN;
        } else if ("DECREASE".equals(type)) {
            // keep stock from going negative
            if (stock.getQuantity() < quantity) {
                throw new InsufficientStockException(
                        "Insufficient stock to decrease. Available: " + stock.getQuantity() + ", requested: " + quantity
                );
            }
            stock.setQuantity(stock.getQuantity() - quantity);
            movementType = MovementType.ADJUSTMENT_OUT;
        } else {
            throw new BadRequestException("Invalid adjustment type. Use INCREASE or DECREASE");
        }

        WarehouseStock saved = stockRepository.save(stock);

        StockMovement movement = new StockMovement();
        movement.setProduct(stock.getBatch().getProduct());
        movement.setWarehouse(stock.getWarehouse());
        movement.setBatch(stock.getBatch());
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setReason(reason);
        movement.setMovementDate(LocalDateTime.now());
        movement.setCreatedBy(currentUserProvider.getCurrentUserOrNull());
        movementRepository.save(movement);

        return saved;
    }
}
