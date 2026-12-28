package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/purchase-orders")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService service;

    @PostMapping
    public PurchaseOrder addOrder(@RequestBody PurchaseOrder order) {
        return service.addOrder(order);
    }

    @GetMapping
    public List<PurchaseOrder> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/{id}")
    public PurchaseOrder getOrderById(@PathVariable Long id) {
        return service.getOrderById(id);
    }

    @PutMapping("/{id}")
    public PurchaseOrder updateOrder(@PathVariable Long id, @RequestBody PurchaseOrder order) {
        return service.updateOrder(id, order);
    }

    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable Long id) {
        service.deleteOrder(id);
        return "Purchase order deleted successfully";
    }
}