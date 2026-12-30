package com.stockTrack.backend.controller;

// alert endpoints

import com.stockTrack.backend.dto.LowStockAlertDto;
import com.stockTrack.backend.dto.NearExpiryAlertDto;
import com.stockTrack.backend.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService service;

    @GetMapping("/low-stock")
    public ResponseEntity<List<LowStockAlertDto>> getLowStockAlerts() {
        return ResponseEntity.ok(service.getLowStockAlerts());
    }

    @GetMapping("/near-expiry")
    public ResponseEntity<List<NearExpiryAlertDto>> getNearExpiryAlerts(
            @RequestParam(defaultValue = "30") int days
    ) {
        return ResponseEntity.ok(service.getNearExpiryAlerts(days));
    }

    @GetMapping("/expired")
    public ResponseEntity<List<NearExpiryAlertDto>> getExpiredAlerts() {
        return ResponseEntity.ok(service.getExpiredAlerts());
    }
}
