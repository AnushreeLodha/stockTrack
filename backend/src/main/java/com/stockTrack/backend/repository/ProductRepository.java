package com.stockTrack.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.stockTrack.backend.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}