package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.StockMovement;
import com.stockTrack.backend.service.StockMovementService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stock-movements")
public class StockMovementController {

    @Autowired
    private StockMovementService service;

    @PostMapping
    public StockMovement addMovement(@RequestBody StockMovement movement) {
        return service.addMovement(movement);
    }

    @GetMapping
    public List<StockMovement> getAllMovements() {
        return service.getAllMovements();
    }

    @GetMapping("/{id}")
    public StockMovement getMovementById(@PathVariable Long id) {
        return service.getMovementById(id);
    }

    @DeleteMapping("/{id}")
    public String deleteMovement(@PathVariable Long id) {
        service.deleteMovement(id);
        return "Stock movement deleted successfully";
    }
}