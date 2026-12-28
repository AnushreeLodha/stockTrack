package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.SalesOrderItem;
import com.stockTrack.backend.service.SalesOrderItemService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sales-order-items")
public class SalesOrderItemController {

    @Autowired
    private SalesOrderItemService service;

    @PostMapping
    public SalesOrderItem addItem(@RequestBody SalesOrderItem item) {
        return service.addItem(item);
    }

    @GetMapping
    public List<SalesOrderItem> getAllItems() {
        return service.getAllItems();
    }

    @GetMapping("/{id}")
    public SalesOrderItem getItemById(@PathVariable Long id) {
        return service.getItemById(id);
    }

    @PutMapping("/{id}")
    public SalesOrderItem updateItem(@PathVariable Long id, @RequestBody SalesOrderItem item) {
        return service.updateItem(id, item);
    }

    @DeleteMapping("/{id}")
    public String deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return "Sales order item deleted successfully";
    }
}