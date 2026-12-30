package com.stockTrack.backend.dto;

// receive order payload

import java.util.List;

public record ReceivePurchaseRequest(
        List<ReceivePurchaseItemRequest> items
) {}
