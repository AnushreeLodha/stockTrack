package com.stockTrack.backend.dto;

import java.math.BigDecimal;

public record OrderSummaryDto(
        long totalOrders,
        long pendingOrders,
        long completedOrders,
        BigDecimal totalValue
) {}
