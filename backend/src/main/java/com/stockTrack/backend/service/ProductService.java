package com.stockTrack.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.entity.Category;
import com.stockTrack.backend.repository.ProductRepository;
import com.stockTrack.backend.repository.CategoryRepository;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    ProductRepository repository;

    @Autowired
    CategoryRepository categoryRepository;

    public Product addProduct(Product product) {
        Category category = categoryRepository.findById(
                product.getCategory().getId()
        ).orElse(null);

        if (category == null) {
            return null;
        }

        product.setCategory(category);
        return repository.save(product);
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public Product getProductById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Product updateProduct(Long id, Product product) {
        Product existing = repository.findById(id).orElse(null);

        if (existing != null) {
            Category category = categoryRepository.findById(
                    product.getCategory().getId()
            ).orElse(null);

            if (category == null) {
                return null;
            }

            existing.setName(product.getName());
            existing.setSku(product.getSku());
            existing.setDescription(product.getDescription());
            existing.setUnit(product.getUnit());
            existing.setReorderLevel(product.getReorderLevel());
            existing.setCategory(category);

            return repository.save(existing);
        }

        return null;
    }

    public void deleteProduct(Long id) {
        repository.deleteById(id);
    }
}