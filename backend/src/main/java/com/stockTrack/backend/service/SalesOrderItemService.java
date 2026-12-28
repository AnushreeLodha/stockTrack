package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.SalesOrderItem;
import com.stockTrack.backend.repository.SalesOrderItemRepository;
import com.stockTrack.backend.repository.SalesOrderRepository;
import com.stockTrack.backend.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesOrderItemService {

    @Autowired
    private SalesOrderItemRepository itemRepository;

    @Autowired
    private SalesOrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public SalesOrderItem addItem(SalesOrderItem item) {

        Long orderId = item.getSalesOrder().getId();
        Long productId = item.getProduct().getId();

        item.setSalesOrder(orderRepository.findById(orderId).orElse(null));
        item.setProduct(productRepository.findById(productId).orElse(null));

        return itemRepository.save(item);
    }

    public List<SalesOrderItem> getAllItems() {
        return itemRepository.findAll();
    }

    public SalesOrderItem getItemById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    public SalesOrderItem updateItem(Long id, SalesOrderItem item) {

        SalesOrderItem existing = itemRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setQuantity(item.getQuantity());
            existing.setSellingPrice(item.getSellingPrice());

            return itemRepository.save(existing);
        }

        return null;
    }

    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }
}