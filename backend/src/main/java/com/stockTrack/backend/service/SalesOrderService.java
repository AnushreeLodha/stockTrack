package com.stockTrack.backend.service;

// sales order logic

import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.entity.SalesOrderStatus;
import com.stockTrack.backend.entity.Warehouse;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.SalesOrderRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final SalesOrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;

    public SalesOrder addOrder(SalesOrder order) {
        Warehouse warehouse = warehouseRepository.findById(order.getWarehouse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + order.getWarehouse().getId()));
        order.setWarehouse(warehouse);
        order.setStatus(SalesOrderStatus.PENDING);
        return orderRepository.save(order);
    }

    public Page<SalesOrder> getOrders(
            String search,
            SalesOrderStatus status,
            Long warehouseId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        return orderRepository.search(search, status, warehouseId, startDate, endDate, pageable);
    }

    public SalesOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found: " + id));
    }

    public SalesOrder updateOrder(Long id, SalesOrder order) {
        SalesOrder existing = getOrderById(id);
        if (existing.getStatus() == SalesOrderStatus.COMPLETED) {
            throw new ConflictException("Completed sales orders cannot be modified");
        }
        Warehouse warehouse = warehouseRepository.findById(order.getWarehouse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + order.getWarehouse().getId()));

        existing.setCustomerName(order.getCustomerName());
        existing.setOrderDate(order.getOrderDate());
        existing.setWarehouse(warehouse);
        return orderRepository.save(existing);
    }

    public void deleteOrder(Long id) {
        SalesOrder existing = getOrderById(id);
        if (existing.getStatus() == SalesOrderStatus.COMPLETED) {
            throw new ConflictException("Completed sales orders cannot be deleted");
        }
        orderRepository.delete(existing);
    }
}
