package com.stockTrack.backend.dto;

import java.util.List;

public record ReceivePurchaseRequest(
        List<ReceivePurchaseItemRequest> items
) {}
