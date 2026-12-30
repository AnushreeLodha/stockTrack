package com.stockTrack.backend.service;

// category logic

import com.stockTrack.backend.entity.Category;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repository;

    public Category addCategory(Category category) {
        if (repository.existsByNameIgnoreCase(category.getName())) {
            throw new ConflictException("Category already exists: " + category.getName());
        }
        return repository.save(category);
    }

    public Page<Category> getCategories(String search, Pageable pageable) {
        return repository.search(search, pageable);
    }

    public Category getCategoryById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    public Category updateCategory(Long id, Category category) {
        Category existing = getCategoryById(id);
        if (!existing.getName().equalsIgnoreCase(category.getName())
                && repository.existsByNameIgnoreCase(category.getName())) {
            throw new ConflictException("Category already exists: " + category.getName());
        }
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        return repository.save(existing);
    }

    public void deleteCategory(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found: " + id);
        }
        repository.deleteById(id);
    }
}
