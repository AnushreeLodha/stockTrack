package com.stockTrack.backend.controller;

// dashboard endpoints

import com.stockTrack.backend.dto.DashboardResponse;
import com.stockTrack.backend.dto.StaffDashboardResponse;
import com.stockTrack.backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboardData() {
        return ResponseEntity.ok(service.getDashboardData());
    }

    @GetMapping("/staff")
    public ResponseEntity<StaffDashboardResponse> getStaffDashboardData() {
        return ResponseEntity.ok(service.getStaffDashboardData());
    }
}
