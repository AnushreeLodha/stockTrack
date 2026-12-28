package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.service.WarehouseStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/warehouse-stock")
public class WarehouseStockController {

    @Autowired
    private WarehouseStockService service;

    @PostMapping
    public WarehouseStock addStock(@RequestBody WarehouseStock stock) {
        return service.addStock(stock);
    }

    @GetMapping
    public List<WarehouseStock> getAllStock() {
        return service.getAllStock();
    }

    @GetMapping("/{id}")
    public WarehouseStock getStockById(@PathVariable Long id) {
        return service.getStockById(id);
    }

    @PutMapping("/{id}")
    public WarehouseStock updateStock(@PathVariable Long id, @RequestBody WarehouseStock stock) {
        return service.updateStock(id, stock);
    }

    @DeleteMapping("/{id}")
    public String deleteStock(@PathVariable Long id) {
        service.deleteStock(id);
        return "Stock deleted successfully";
    }
}