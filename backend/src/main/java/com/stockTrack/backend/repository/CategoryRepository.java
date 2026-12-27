package com.stockTrack.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.stockTrack.backend.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}