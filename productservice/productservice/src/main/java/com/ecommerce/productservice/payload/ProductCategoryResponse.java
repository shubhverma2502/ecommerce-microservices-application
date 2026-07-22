package com.ecommerce.productservice.payload;

import com.ecommerce.productservice.enums.ProductCategoryTypeEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductCategoryResponse {

    private Long id;

    private ProductCategoryTypeEnum categoryName;

    private String displayName;

    private Boolean active;
}
