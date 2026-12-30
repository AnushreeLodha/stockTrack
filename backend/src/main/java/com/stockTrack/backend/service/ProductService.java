package com.stockTrack.backend.service;

// product logic

import com.stockTrack.backend.entity.Category;
import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.CategoryRepository;
import com.stockTrack.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;

    public Product addProduct(Product product) {
        if (repository.existsBySkuIgnoreCase(product.getSku())) {
            throw new ConflictException("SKU already exists: " + product.getSku());
        }
        Category category = categoryRepository.findById(product.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + product.getCategory().getId()));
        product.setCategory(category);
        return repository.save(product);
    }

    public Page<Product> getProducts(String search, Long categoryId, Pageable pageable) {
        return repository.search(search, categoryId, pageable);
    }

    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public Product updateProduct(Long id, Product product) {
        Product existing = getProductById(id);
        if (!existing.getSku().equalsIgnoreCase(product.getSku())
                && repository.existsBySkuIgnoreCase(product.getSku())) {
            throw new ConflictException("SKU already exists: " + product.getSku());
        }
        Category category = categoryRepository.findById(product.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + product.getCategory().getId()));

        existing.setName(product.getName());
        existing.setSku(product.getSku());
        existing.setDescription(product.getDescription());
        existing.setUnit(product.getUnit());
        existing.setReorderLevel(product.getReorderLevel());
        existing.setCategory(category);
        return repository.save(existing);
    }

    public void deleteProduct(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
        repository.deleteById(id);
    }
}
