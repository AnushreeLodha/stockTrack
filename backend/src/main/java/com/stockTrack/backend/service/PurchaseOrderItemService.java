package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.PurchaseOrderItem;
import com.stockTrack.backend.repository.PurchaseOrderItemRepository;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import com.stockTrack.backend.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseOrderItemService {

    @Autowired
    private PurchaseOrderItemRepository itemRepository;

    @Autowired
    private PurchaseOrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public PurchaseOrderItem addItem(PurchaseOrderItem item) {

        Long orderId = item.getPurchaseOrder().getId();
        Long productId = item.getProduct().getId();

        item.setPurchaseOrder(orderRepository.findById(orderId).orElse(null));
        item.setProduct(productRepository.findById(productId).orElse(null));

        return itemRepository.save(item);
    }

    public List<PurchaseOrderItem> getAllItems() {
        return itemRepository.findAll();
    }

    public PurchaseOrderItem getItemById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    public PurchaseOrderItem updateItem(Long id, PurchaseOrderItem item) {

        PurchaseOrderItem existing = itemRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setQuantity(item.getQuantity());
            existing.setUnitPrice(item.getUnitPrice());

            return itemRepository.save(existing);
        }

        return null;
    }

    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }
}