package com.stockTrack.backend.controller;

// complete sale API

import com.stockTrack.backend.entity.SalesOrder;
import com.stockTrack.backend.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService service;

    @PostMapping("/process/{orderId}")
    public ResponseEntity<SalesOrder> processSale(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.processSale(orderId));
    }
}
