package com.stockTrack.backend.service;

// sales item logic

import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.entity.SalesOrderItem;
import com.stockTrack.backend.entity.SalesOrderStatus;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.ProductRepository;
import com.stockTrack.backend.repository.SalesOrderItemRepository;
import com.stockTrack.backend.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesOrderItemService {

    private final SalesOrderItemRepository itemRepository;
    private final SalesOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public SalesOrderItem addItem(SalesOrderItem item) {
        SalesOrder order = orderRepository.findById(item.getSalesOrder().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found: " + item.getSalesOrder().getId()));
        if (order.getStatus() == SalesOrderStatus.COMPLETED) {
            throw new ConflictException("Cannot add items to a completed sales order");
        }
        Product product = productRepository.findById(item.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));

        item.setSalesOrder(order);
        item.setProduct(product);
        return itemRepository.save(item);
    }

    public Page<SalesOrderItem> getItems(String search, Long salesOrderId, Pageable pageable) {
        return itemRepository.search(search, salesOrderId, pageable);
    }

    public List<SalesOrderItem> getItemsByOrderId(Long orderId) {
        return itemRepository.findBySalesOrderId(orderId);
    }

    public SalesOrderItem getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order item not found: " + id));
    }

    public SalesOrderItem updateItem(Long id, SalesOrderItem item) {
        SalesOrderItem existing = getItemById(id);
        if (existing.getSalesOrder().getStatus() == SalesOrderStatus.COMPLETED) {
            throw new ConflictException("Cannot modify items on a completed sales order");
        }
        existing.setQuantity(item.getQuantity());
        existing.setSellingPrice(item.getSellingPrice());
        return itemRepository.save(existing);
    }

    public void deleteItem(Long id) {
        SalesOrderItem existing = getItemById(id);
        if (existing.getSalesOrder().getStatus() == SalesOrderStatus.COMPLETED) {
            throw new ConflictException("Cannot delete items from a completed sales order");
        }
        itemRepository.delete(existing);
    }
}
