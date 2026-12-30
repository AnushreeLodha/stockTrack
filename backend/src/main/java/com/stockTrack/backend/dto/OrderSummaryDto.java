package com.stockTrack.backend.dto;

// order totals summary

import java.math.BigDecimal;

public record OrderSummaryDto(
        long totalOrders,
        long pendingOrders,
        long completedOrders,
        BigDecimal totalValue
) {}
