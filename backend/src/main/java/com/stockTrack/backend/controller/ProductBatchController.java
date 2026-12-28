package com.stockTrack.backend.controller;

import com.stockTrack.backend.entity.ProductBatch;
import com.stockTrack.backend.service.ProductBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/batches")
public class ProductBatchController {

    @Autowired
    private ProductBatchService service;

    @PostMapping
    public ProductBatch addBatch(@RequestBody ProductBatch batch) {
        return service.addBatch(batch);
    }

    @GetMapping
    public List<ProductBatch> getAllBatches() {
        return service.getAllBatches();
    }

    @GetMapping("/{id}")
    public ProductBatch getBatchById(@PathVariable Long id) {
        return service.getBatchById(id);
    }

    @PutMapping("/{id}")
    public ProductBatch updateBatch(@PathVariable Long id, @RequestBody ProductBatch batch) {
        return service.updateBatch(id, batch);
    }

    @DeleteMapping("/{id}")
    public String deleteBatch(@PathVariable Long id) {
        service.deleteBatch(id);
        return "Batch deleted successfully";
    }
}