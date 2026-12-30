package com.stockTrack.backend.service;

// purchase item logic

import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.entity.PurchaseOrderItem;
import com.stockTrack.backend.entity.PurchaseOrderStatus;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.ProductRepository;
import com.stockTrack.backend.repository.PurchaseOrderItemRepository;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderItemService {

    private final PurchaseOrderItemRepository itemRepository;
    private final PurchaseOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderItem addItem(PurchaseOrderItem item) {
        PurchaseOrder order = orderRepository.findById(item.getPurchaseOrder().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + item.getPurchaseOrder().getId()));
        if (order.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Cannot add items to a received purchase order");
        }
        Product product = productRepository.findById(item.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));

        item.setPurchaseOrder(order);
        item.setProduct(product);
        return itemRepository.save(item);
    }

    public Page<PurchaseOrderItem> getItems(String search, Long purchaseOrderId, Pageable pageable) {
        return itemRepository.search(search, purchaseOrderId, pageable);
    }

    public List<PurchaseOrderItem> getItemsByOrderId(Long orderId) {
        return itemRepository.findByPurchaseOrderId(orderId);
    }

    public PurchaseOrderItem getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order item not found: " + id));
    }

    public PurchaseOrderItem updateItem(Long id, PurchaseOrderItem item) {
        PurchaseOrderItem existing = getItemById(id);
        if (existing.getPurchaseOrder().getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Cannot modify items on a received purchase order");
        }
        existing.setQuantity(item.getQuantity());
        existing.setUnitPrice(item.getUnitPrice());
        return itemRepository.save(existing);
    }

    public void deleteItem(Long id) {
        PurchaseOrderItem existing = getItemById(id);
        if (existing.getPurchaseOrder().getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Cannot delete items from a received purchase order");
        }
        itemRepository.delete(existing);
    }
}
