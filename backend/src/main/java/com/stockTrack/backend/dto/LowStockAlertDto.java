package com.stockTrack.backend.dto;

import com.stockTrack.backend.entity.Product;

public record LowStockAlertDto(
        Product product,
        Long totalStock
) {}
