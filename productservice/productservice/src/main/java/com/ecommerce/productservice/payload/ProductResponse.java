package com.ecommerce.productservice.payload;


import com.ecommerce.productservice.enums.ProductStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String brand;

    private String categoryName;

    private ProductStatusEnum status;

    private Integer quantity;

    private Integer availableQuantity;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
