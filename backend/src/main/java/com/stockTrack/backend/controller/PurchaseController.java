package com.stockTrack.backend.controller;

// receive purchase API

import com.stockTrack.backend.dto.ReceivePurchaseRequest;
import com.stockTrack.backend.entity.PurchaseOrder;
import com.stockTrack.backend.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService service;

    @PostMapping("/receive/{orderId}")
    public ResponseEntity<PurchaseOrder> receivePurchase(
            @PathVariable Long orderId,
            @RequestBody(required = false) ReceivePurchaseRequest request
    ) {
        return ResponseEntity.ok(service.receivePurchase(orderId, request));
    }
}
