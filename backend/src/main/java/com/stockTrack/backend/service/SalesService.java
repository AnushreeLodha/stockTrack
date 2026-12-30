package com.stockTrack.backend.service;

import com.stockTrack.backend.config.CurrentUserProvider;
import com.stockTrack.backend.entity.MovementType;
import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.entity.SalesOrderItem;
import com.stockTrack.backend.entity.SalesOrderStatus;
import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.InsufficientStockException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.SalesOrderItemRepository;
import com.stockTrack.backend.repository.SalesOrderRepository;
import com.stockTrack.backend.repository.StockMovementRepository;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final SalesOrderRepository orderRepository;
    private final SalesOrderItemRepository itemRepository;
    private final WarehouseStockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public SalesOrder processSale(Long orderId) {
        SalesOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found: " + orderId));

        if (order.getStatus() != SalesOrderStatus.PENDING) {
            throw new ConflictException("Only pending sales orders can be completed");
        }

        List<SalesOrderItem> items = itemRepository.findBySalesOrderId(orderId);
        if (items.isEmpty()) {
            throw new BadRequestException("Cannot complete a sales order with no items");
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        for (SalesOrderItem item : items) {
            int required = item.getQuantity();
            if (required <= 0) {
                throw new BadRequestException("Invalid sale quantity for product: " + item.getProduct().getName());
            }

            // pull non-expired batches sorted earliest expiry first (null expiry goes last)
            List<WarehouseStock> stocks = stockRepository.findAvailableForFefo(
                    item.getProduct().getId(),
                    order.getWarehouse().getId(),
                    today
            );

            int totalAvailable = 0;
            for (WarehouseStock stock : stocks) {
                totalAvailable += stock.getQuantity();
            }

            // throws inside @Transactional so any earlier item deductions roll back
            if (totalAvailable < required) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + item.getProduct().getName()
                                + " in " + order.getWarehouse().getName()
                                + ". Available: " + totalAvailable + ", required: " + required
                );
            }

            for (WarehouseStock stock : stocks) {
                if (required == 0) {
                    break;
                }

                int available = stock.getQuantity();
                int used = Math.min(required, available);

                stock.setQuantity(available - used);
                stockRepository.save(stock);

                StockMovement movement = new StockMovement();
                movement.setProduct(item.getProduct());
                movement.setWarehouse(order.getWarehouse());
                movement.setBatch(stock.getBatch());
                movement.setMovementType(MovementType.SALE);
                movement.setQuantity(used);
                movement.setReason("Sales order #" + orderId + " completed");
                movement.setMovementDate(now);
                movement.setCreatedBy(currentUserProvider.getCurrentUserOrNull());
                movementRepository.save(movement);

                required -= used;
            }
        }

        order.setStatus(SalesOrderStatus.COMPLETED);
        return orderRepository.save(order);
    }
}
