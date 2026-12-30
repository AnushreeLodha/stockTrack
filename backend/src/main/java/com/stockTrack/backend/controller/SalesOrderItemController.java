package com.stockTrack.backend.controller;

// sales items API

import com.stockTrack.backend.dto.MessageResponse;
import com.stockTrack.backend.entity.SalesOrderItem;
import com.stockTrack.backend.service.SalesOrderItemService;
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
@RequestMapping("/sales-order-items")
@RequiredArgsConstructor
public class SalesOrderItemController {

    private final SalesOrderItemService service;

    @PostMapping
    public ResponseEntity<SalesOrderItem> addItem(@Valid @RequestBody SalesOrderItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addItem(item));
    }

    @GetMapping
    public ResponseEntity<Page<SalesOrderItem>> getItems(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long salesOrderId,
            @PageableDefault(size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(service.getItems(search, salesOrderId, pageable));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<SalesOrderItem>> getItemsByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.getItemsByOrderId(orderId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderItem> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getItemById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SalesOrderItem> updateItem(@PathVariable Long id, @Valid @RequestBody SalesOrderItem item) {
        return ResponseEntity.ok(service.updateItem(id, item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return ResponseEntity.ok(new MessageResponse("Sales order item deleted successfully"));
    }
}
