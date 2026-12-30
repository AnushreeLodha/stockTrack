package com.stockTrack.backend.controller;

// read-only stock API

import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.service.WarehouseStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/warehouse-stock")
@RequiredArgsConstructor
public class WarehouseStockController {

    private final WarehouseStockService service;

    @GetMapping
    public ResponseEntity<Page<WarehouseStock>> getStock(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "false") boolean inStockOnly,
            @PageableDefault(size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(service.getStock(search, warehouseId, productId, inStockOnly, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseStock> getStockById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStockById(id));
    }
}
