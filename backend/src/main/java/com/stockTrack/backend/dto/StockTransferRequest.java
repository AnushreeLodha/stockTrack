package com.stockTrack.backend.dto;

// transfer payload

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockTransferRequest(
        @NotNull(message = "Source stock ID is required")
        Long stockId,

        @NotNull(message = "Destination warehouse ID is required")
        Long destinationWarehouseId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity
) {}
