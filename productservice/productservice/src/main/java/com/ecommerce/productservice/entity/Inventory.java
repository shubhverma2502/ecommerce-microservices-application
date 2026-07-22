package com.ecommerce.productservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "inventory")
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id",
            nullable = false,
            unique = true)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Builder.Default
    @Column(nullable = false)
    private Integer reservedQuantity = 0;

    @Column(nullable = false)
    private Integer availableQuantity;

    @Builder.Default
    @Column(nullable = false)
    private Integer reorderLevel = 10;

    @Builder.Default
    @Column(nullable = false)
    private Boolean inStock = true;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    public void updateInventory() {
        if (reservedQuantity == null) {
            reservedQuantity = 0;
        }

        availableQuantity = quantity - reservedQuantity;
        inStock = availableQuantity > 0;
        lastUpdated = LocalDateTime.now();
    }
}
