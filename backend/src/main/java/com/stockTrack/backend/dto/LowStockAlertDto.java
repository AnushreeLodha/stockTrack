package com.stockTrack.backend.dto;

// low stock alert row

import com.stockTrack.backend.entity.Product;

public record LowStockAlertDto(
        Product product,
        Long totalStock
) {}
