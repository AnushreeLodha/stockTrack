package com.stockTrack.backend.service;

import com.stockTrack.backend.config.CurrentUserProvider;
import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.entity.Warehouse;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.InsufficientStockException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final WarehouseStockRepository stockRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public WarehouseStock transferStock(Long stockId, Long destinationWarehouseId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("Transfer quantity must be greater than zero");
        }

        WarehouseStock sourceStock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Source stock record not found: " + stockId));

        Warehouse destination = warehouseRepository.findById(destinationWarehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination warehouse not found: " + destinationWarehouseId));

        if (sourceStock.getWarehouse().getId().equals(destinationWarehouseId)) {
            throw new BadRequestException("Source and destination warehouses cannot be the same");
        }

        if (sourceStock.getQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock to transfer. Available: " + sourceStock.getQuantity() + ", requested: " + quantity
            );
        }

        // deduct source and credit destination in the same transaction
        sourceStock.setQuantity(sourceStock.getQuantity() - quantity);
        stockRepository.save(sourceStock);

        WarehouseStock destinationStock = stockRepository
                .findByWarehouseIdAndBatchId(destinationWarehouseId, sourceStock.getBatch().getId())
                .orElseGet(() -> {
                    WarehouseStock ws = new WarehouseStock();
                    ws.setWarehouse(destination);
                    ws.setBatch(sourceStock.getBatch());
                    ws.setQuantity(0);
                    return ws;
                });

        destinationStock.setQuantity(destinationStock.getQuantity() + quantity);
        WarehouseStock savedDestination = stockRepository.save(destinationStock);

        LocalDateTime now = LocalDateTime.now();

        // write both legs of the transfer to the ledger
        StockMovement out = new StockMovement();
        out.setProduct(sourceStock.getBatch().getProduct());
        out.setWarehouse(sourceStock.getWarehouse());
        out.setBatch(sourceStock.getBatch());
        out.setMovementType(MovementType.TRANSFER_OUT);
        out.setQuantity(quantity);
        out.setReason("Transferred to " + destination.getName());
        out.setMovementDate(now);
        out.setCreatedBy(currentUserProvider.getCurrentUserOrNull());
        movementRepository.save(out);

        StockMovement in = new StockMovement();
        in.setProduct(sourceStock.getBatch().getProduct());
        in.setWarehouse(destination);
        in.setBatch(sourceStock.getBatch());
        in.setMovementType(MovementType.TRANSFER_IN);
        in.setQuantity(quantity);
        in.setReason("Transferred from " + sourceStock.getWarehouse().getName());
        in.setMovementDate(now);
        in.setCreatedBy(currentUserProvider.getCurrentUserOrNull());
        movementRepository.save(in);

        return savedDestination;
    }
}
