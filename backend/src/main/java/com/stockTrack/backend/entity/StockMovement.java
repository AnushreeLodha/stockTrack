package com.stockTrack.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

// insert-only audit ledger; Hibernate blocks updates and all columns are non-updatable
@Entity
@Immutable
@Table(name = "stock_movements")
@Data
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @ManyToOne(optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false, updatable = false)
    private Warehouse warehouse;

    @ManyToOne
    @JoinColumn(name = "batch_id", updatable = false)
    private ProductBatch batch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private MovementType movementType;

    @Column(nullable = false, updatable = false)
    private Integer quantity;

    @Column(updatable = false)
    private String reason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime movementDate;

    @ManyToOne
    @JoinColumn(name = "created_by_id", updatable = false)
    private User createdBy;
}
