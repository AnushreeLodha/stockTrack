package com.stockTrack.backend.controller;

// batch CRUD API

import com.stockTrack.backend.dto.MessageResponse;
import com.stockTrack.backend.entity.ProductBatch;
import com.stockTrack.backend.service.ProductBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/batches")
@RequiredArgsConstructor
public class ProductBatchController {

    private final ProductBatchService service;

    @PostMapping
    public ResponseEntity<ProductBatch> addBatch(@Valid @RequestBody ProductBatch batch) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addBatch(batch));
    }

    @GetMapping
    public ResponseEntity<Page<ProductBatch>> getBatches(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String expiryStatus,
            @PageableDefault(size = 10, sort = "expiryDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(service.getBatches(search, productId, expiryStatus, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductBatch> getBatchById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getBatchById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductBatch> updateBatch(@PathVariable Long id, @Valid @RequestBody ProductBatch batch) {
        return ResponseEntity.ok(service.updateBatch(id, batch));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteBatch(@PathVariable Long id) {
        service.deleteBatch(id);
        return ResponseEntity.ok(new MessageResponse("Batch deleted successfully"));
    }
}
