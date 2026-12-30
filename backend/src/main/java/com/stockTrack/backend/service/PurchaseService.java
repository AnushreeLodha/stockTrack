package com.stockTrack.backend.service;

import com.stockTrack.backend.config.CurrentUserProvider;
import com.stockTrack.backend.dto.ReceivePurchaseItemRequest;
import com.stockTrack.backend.dto.ReceivePurchaseRequest;
import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.ProductBatch;
import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.entity.PurchaseOrderItem;
import com.stockTrack.backend.entity.PurchaseOrderStatus;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.ProductBatchRepository;
import com.stockTrack.backend.repository.PurchaseOrderItemRepository;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseOrderRepository orderRepository;
    private final PurchaseOrderItemRepository itemRepository;
    private final ProductBatchRepository batchRepository;
    private final WarehouseStockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public PurchaseOrder receivePurchase(Long orderId, ReceivePurchaseRequest request) {
        PurchaseOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + orderId));

        // stop double receiving the same order (would duplicate batches and stock)
        if (order.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Purchase order #" + orderId + " has already been received");
        }

        List<PurchaseOrderItem> items = itemRepository.findByPurchaseOrderId(orderId);
        if (items.isEmpty()) {
            throw new BadRequestException("Cannot receive a purchase order with no items");
        }

        Map<Long, ReceivePurchaseItemRequest> overrides = new HashMap<>();
        if (request != null && request.items() != null) {
            for (ReceivePurchaseItemRequest itemReq : request.items()) {
                if (itemReq.purchaseOrderItemId() != null) {
                    overrides.put(itemReq.purchaseOrderItemId(), itemReq);
                }
            }
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        for (PurchaseOrderItem item : items) {
            ReceivePurchaseItemRequest override = overrides.get(item.getId());

            // use custom batch number if given, otherwise generate a unique one
            String batchNumber = (override != null && override.batchNumber() != null && !override.batchNumber().isBlank())
                    ? override.batchNumber().trim()
                    : generateBatchNumber(orderId, item.getId());

            LocalDate mfgDate = (override != null && override.manufacturingDate() != null)
                    ? override.manufacturingDate()
                    : today;

            LocalDate expiryDate = (override != null && override.expiryDate() != null)
                    ? override.expiryDate()
                    : null;

            if (expiryDate != null && expiryDate.isBefore(mfgDate)) {
                throw new BadRequestException("Expiry date cannot be before manufacturing date for item #" + item.getId());
            }

            if (batchRepository.existsByProductIdAndBatchNumberIgnoreCase(item.getProduct().getId(), batchNumber)) {
                throw new ConflictException(
                        "Batch number '" + batchNumber + "' already exists for product " + item.getProduct().getName()
                );
            }

            ProductBatch batch = new ProductBatch();
            batch.setBatchNumber(batchNumber);
            batch.setManufacturingDate(mfgDate);
            batch.setExpiryDate(expiryDate);
            batch.setPurchasePrice(item.getUnitPrice());
            batch.setProduct(item.getProduct());
            batch = batchRepository.save(batch);

            WarehouseStock stock = new WarehouseStock();
            stock.setWarehouse(order.getWarehouse());
            stock.setBatch(batch);
            stock.setQuantity(item.getQuantity());
            stockRepository.save(stock);

            StockMovement movement = new StockMovement();
            movement.setProduct(item.getProduct());
            movement.setWarehouse(order.getWarehouse());
            movement.setBatch(batch);
            movement.setMovementType(MovementType.PURCHASE);
            movement.setQuantity(item.getQuantity());
            movement.setReason("Purchase order #" + orderId + " received");
            movement.setMovementDate(now);
            movement.setCreatedBy(currentUserProvider.getCurrentUserOrNull());
            movementRepository.save(movement);
        }

        order.setStatus(PurchaseOrderStatus.RECEIVED);
        return orderRepository.save(order);
    }

    private String generateBatchNumber(Long orderId, Long itemId) {
        String shortSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PO" + orderId + "-I" + itemId + "-" + shortSuffix;
    }
}
