package com.stockTrack.backend.controller;

// warehouse transfer API

import com.stockTrack.backend.dto.StockTransferRequest;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService service;

    @PostMapping
    public ResponseEntity<WarehouseStock> transferStock(@Valid @RequestBody StockTransferRequest request) {
        return ResponseEntity.ok(service.transferStock(
                request.stockId(),
                request.destinationWarehouseId(),
                request.quantity()
        ));
    }
}
