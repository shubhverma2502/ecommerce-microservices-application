package com.ecommerce.productservice.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryResponse {

    private Long productId;

    private Integer quantity;

    private Integer reservedQuantity;

    private Integer availableQuantity;

    private Boolean inStock;
}
