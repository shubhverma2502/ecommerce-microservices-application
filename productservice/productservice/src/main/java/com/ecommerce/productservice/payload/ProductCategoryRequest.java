package com.ecommerce.productservice.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductCategoryRequest {

    @NotBlank(message = "Display name is required")
    private String displayName;

    private Boolean active;
}
