package com.stockTrack.backend.controller;

// manual adjustment API

import com.stockTrack.backend.dto.StockAdjustmentRequest;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.service.AdjustmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stock-adjustments")
@RequiredArgsConstructor
public class AdjustmentController {

    private final AdjustmentService adjustmentService;

    @PostMapping
    public ResponseEntity<WarehouseStock> adjustStock(@Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(adjustmentService.adjustStock(request));
    }
}
