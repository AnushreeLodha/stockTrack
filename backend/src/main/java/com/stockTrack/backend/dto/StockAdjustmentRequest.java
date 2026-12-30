package com.stockTrack.backend.dto;

// adjustment payload

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class StockAdjustmentRequest {

    @NotNull(message = "Stock record ID is required")
    private Long stockId;

    @NotBlank(message = "Adjustment type is required (INCREASE or DECREASE)")
    private String type;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @NotBlank(message = "Reason is required for manual adjustments")
    private String reason;
}
