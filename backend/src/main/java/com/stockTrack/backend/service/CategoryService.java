package com.stockTrack.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.stockTrack.backend.entity.Category;
import com.stockTrack.backend.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    CategoryRepository repository;

    public Category addCategory(Category category) {
        return repository.save(category);
    }

    public List<Category> getAllCategories() {
        return repository.findAll();
    }

    public Category getCategoryById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Category updateCategory(Long id, Category category) {
        Category existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());

            return repository.save(existing);
        }

        return null;
    }

    public void deleteCategory(Long id) {
        repository.deleteById(id);
    }
}