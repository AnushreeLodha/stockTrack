package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.ProductBatch;
import com.stockTrack.backend.repository.ProductBatchRepository;
import com.stockTrack.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductBatchService {

    @Autowired
    private ProductBatchRepository batchRepository;

    @Autowired
    private ProductRepository productRepository;

    public ProductBatch addBatch(ProductBatch batch) {
        Long productId = batch.getProduct().getId();

        batch.setProduct(productRepository.findById(productId).orElse(null));

        return batchRepository.save(batch);
    }

    public List<ProductBatch> getAllBatches() {
        return batchRepository.findAll();
    }

    public ProductBatch getBatchById(Long id) {
        return batchRepository.findById(id).orElse(null);
    }

    public ProductBatch updateBatch(Long id, ProductBatch batch) {
        ProductBatch existing = batchRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setBatchNumber(batch.getBatchNumber());
            existing.setManufacturingDate(batch.getManufacturingDate());
            existing.setExpiryDate(batch.getExpiryDate());
            existing.setPurchasePrice(batch.getPurchasePrice());

            Long productId = batch.getProduct().getId();
            existing.setProduct(productRepository.findById(productId).orElse(null));

            return batchRepository.save(existing);
        }

        return null;
    }

    public void deleteBatch(Long id) {
        batchRepository.deleteById(id);
    }
}