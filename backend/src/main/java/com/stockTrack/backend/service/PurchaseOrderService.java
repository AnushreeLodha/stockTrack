package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import com.stockTrack.backend.repository.SupplierRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository orderRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    public PurchaseOrder addOrder(PurchaseOrder order) {

        Long supplierId = order.getSupplier().getId();
        Long warehouseId = order.getWarehouse().getId();

        order.setSupplier(supplierRepository.findById(supplierId).orElse(null));
        order.setWarehouse(warehouseRepository.findById(warehouseId).orElse(null));

        return orderRepository.save(order);
    }

    public List<PurchaseOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public PurchaseOrder getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public PurchaseOrder updateOrder(Long id, PurchaseOrder order) {

        PurchaseOrder existing = orderRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setOrderDate(order.getOrderDate());
            existing.setStatus(order.getStatus());

            Long supplierId = order.getSupplier().getId();
            Long warehouseId = order.getWarehouse().getId();

            existing.setSupplier(supplierRepository.findById(supplierId).orElse(null));
            existing.setWarehouse(warehouseRepository.findById(warehouseId).orElse(null));

            return orderRepository.save(existing);
        }

        return null;
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}