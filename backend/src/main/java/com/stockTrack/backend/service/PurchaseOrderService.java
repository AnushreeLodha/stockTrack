package com.stockTrack.backend.service;

// purchase order logic

import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.entity.PurchaseOrderStatus;
import com.stockTrack.backend.entity.Supplier;
import com.stockTrack.backend.entity.Warehouse;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.PurchaseOrderRepository;
import com.stockTrack.backend.repository.SupplierRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;

    public PurchaseOrder addOrder(PurchaseOrder order) {
        Supplier supplier = supplierRepository.findById(order.getSupplier().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + order.getSupplier().getId()));
        Warehouse warehouse = warehouseRepository.findById(order.getWarehouse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + order.getWarehouse().getId()));

        order.setSupplier(supplier);
        order.setWarehouse(warehouse);
        order.setStatus(PurchaseOrderStatus.PENDING);
        return orderRepository.save(order);
    }

    public Page<PurchaseOrder> getOrders(
            String search,
            PurchaseOrderStatus status,
            Long supplierId,
            Long warehouseId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        return orderRepository.search(search, status, supplierId, warehouseId, startDate, endDate, pageable);
    }

    public PurchaseOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));
    }

    public PurchaseOrder updateOrder(Long id, PurchaseOrder order) {
        PurchaseOrder existing = getOrderById(id);
        if (existing.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Received purchase orders cannot be modified");
        }

        Supplier supplier = supplierRepository.findById(order.getSupplier().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + order.getSupplier().getId()));
        Warehouse warehouse = warehouseRepository.findById(order.getWarehouse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + order.getWarehouse().getId()));

        existing.setOrderDate(order.getOrderDate());
        existing.setSupplier(supplier);
        existing.setWarehouse(warehouse);
        return orderRepository.save(existing);
    }

    public void deleteOrder(Long id) {
        PurchaseOrder existing = getOrderById(id);
        if (existing.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new ConflictException("Received purchase orders cannot be deleted");
        }
        orderRepository.delete(existing);
    }
}
