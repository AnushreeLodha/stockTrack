package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.repository.SalesOrderRepository;
import com.stockTrack.backend.repository.WarehouseRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesOrderService {

    @Autowired
    private SalesOrderRepository orderRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    public SalesOrder addOrder(SalesOrder order) {

        Long warehouseId = order.getWarehouse().getId();

        order.setWarehouse(
                warehouseRepository.findById(warehouseId).orElse(null)
        );

        return orderRepository.save(order);
    }

    public List<SalesOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public SalesOrder getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public SalesOrder updateOrder(Long id, SalesOrder order) {

        SalesOrder existing = orderRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setCustomerName(order.getCustomerName());
            existing.setOrderDate(order.getOrderDate());
            existing.setStatus(order.getStatus());

            Long warehouseId = order.getWarehouse().getId();

            existing.setWarehouse(
                    warehouseRepository.findById(warehouseId).orElse(null)
            );

            return orderRepository.save(existing);
        }

        return null;
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}