package com.ecommerce.productservice.entity;

import com.ecommerce.productservice.enums.ProductCategoryTypeEnum;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "product_category")
@Builder
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private ProductCategoryTypeEnum categoryName;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private Boolean active = true;
}
