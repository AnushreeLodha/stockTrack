package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.PurchaseOrderItem;
import com.stockTrack.backend.service.PurchaseOrderItemService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/purchase-order-items")
public class PurchaseOrderItemController {

    @Autowired
    private PurchaseOrderItemService service;

    @PostMapping
    public PurchaseOrderItem addItem(@RequestBody PurchaseOrderItem item) {
        return service.addItem(item);
    }

    @GetMapping
    public List<PurchaseOrderItem> getAllItems() {
        return service.getAllItems();
    }

    @GetMapping("/{id}")
    public PurchaseOrderItem getItemById(@PathVariable Long id) {
        return service.getItemById(id);
    }

    @PutMapping("/{id}")
    public PurchaseOrderItem updateItem(@PathVariable Long id, @RequestBody PurchaseOrderItem item) {
        return service.updateItem(id, item);
    }

    @DeleteMapping("/{id}")
    public String deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return "Purchase order item deleted successfully";
    }
}