package com.stockTrack.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "product_batches")
@Data
public class ProductBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String batchNumber;

    private LocalDate manufacturingDate;

    private LocalDate expiryDate;

    private BigDecimal purchasePrice;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}