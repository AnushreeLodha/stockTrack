package com.stockTrack.backend.controller;

// purchase items API

import com.stockTrack.backend.dto.MessageResponse;
import com.stockTrack.backend.entity.PurchaseOrderItem;
import com.stockTrack.backend.service.PurchaseOrderItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/purchase-order-items")
@RequiredArgsConstructor
public class PurchaseOrderItemController {

    private final PurchaseOrderItemService service;

    @PostMapping
    public ResponseEntity<PurchaseOrderItem> addItem(@Valid @RequestBody PurchaseOrderItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addItem(item));
    }

    @GetMapping
    public ResponseEntity<Page<PurchaseOrderItem>> getItems(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long purchaseOrderId,
            @PageableDefault(size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(service.getItems(search, purchaseOrderId, pageable));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PurchaseOrderItem>> getItemsByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.getItemsByOrderId(orderId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrderItem> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getItemById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PurchaseOrderItem> updateItem(@PathVariable Long id, @Valid @RequestBody PurchaseOrderItem item) {
        return ResponseEntity.ok(service.updateItem(id, item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return ResponseEntity.ok(new MessageResponse("Purchase order item deleted successfully"));
    }
}
