package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.service.SalesOrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sales-orders")
public class SalesOrderController {

    @Autowired
    private SalesOrderService service;

    @PostMapping
    public SalesOrder addOrder(@RequestBody SalesOrder order) {
        return service.addOrder(order);
    }

    @GetMapping
    public List<SalesOrder> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/{id}")
    public SalesOrder getOrderById(@PathVariable Long id) {
        return service.getOrderById(id);
    }

    @PutMapping("/{id}")
    public SalesOrder updateOrder(@PathVariable Long id, @RequestBody SalesOrder order) {
        return service.updateOrder(id, order);
    }

    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable Long id) {
        service.deleteOrder(id);
        return "Sales order deleted successfully";
    }
}