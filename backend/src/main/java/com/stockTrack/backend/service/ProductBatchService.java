package com.stockTrack.backend.service;

// batch logic

import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.entity.ProductBatch;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.ProductBatchRepository;
import com.stockTrack.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProductBatchService {

    private final ProductBatchRepository batchRepository;
    private final ProductRepository productRepository;

    public ProductBatch addBatch(ProductBatch batch) {
        validateDates(batch.getManufacturingDate(), batch.getExpiryDate());
        Product product = productRepository.findById(batch.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + batch.getProduct().getId()));
        if (batchRepository.existsByProductIdAndBatchNumberIgnoreCase(product.getId(), batch.getBatchNumber())) {
            throw new ConflictException("Batch number already exists for this product");
        }
        batch.setProduct(product);
        return batchRepository.save(batch);
    }

    public Page<ProductBatch> getBatches(String search, Long productId, String expiryStatus, Pageable pageable) {
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(30);
        String normalized = (expiryStatus == null || expiryStatus.isBlank()) ? null : expiryStatus.trim().toUpperCase();
        return batchRepository.search(search, productId, normalized, today, cutoff, pageable);
    }

    public ProductBatch getBatchById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + id));
    }

    public ProductBatch updateBatch(Long id, ProductBatch batch) {
        validateDates(batch.getManufacturingDate(), batch.getExpiryDate());
        ProductBatch existing = getBatchById(id);
        Product product = productRepository.findById(batch.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + batch.getProduct().getId()));

        boolean identityChanged = !existing.getProduct().getId().equals(product.getId())
                || !existing.getBatchNumber().equalsIgnoreCase(batch.getBatchNumber());
        if (identityChanged && batchRepository.existsByProductIdAndBatchNumberIgnoreCase(product.getId(), batch.getBatchNumber())) {
            throw new ConflictException("Batch number already exists for this product");
        }

        existing.setBatchNumber(batch.getBatchNumber());
        existing.setManufacturingDate(batch.getManufacturingDate());
        existing.setExpiryDate(batch.getExpiryDate());
        existing.setPurchasePrice(batch.getPurchasePrice());
        existing.setProduct(product);
        return batchRepository.save(existing);
    }

    public void deleteBatch(Long id) {
        if (!batchRepository.existsById(id)) {
            throw new ResourceNotFoundException("Batch not found: " + id);
        }
        batchRepository.deleteById(id);
    }

    private void validateDates(LocalDate manufacturingDate, LocalDate expiryDate) {
        if (manufacturingDate != null && expiryDate != null && expiryDate.isBefore(manufacturingDate)) {
            throw new BadRequestException("Expiry date cannot be before manufacturing date");
        }
    }
}
