package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.config.FeignClientConfig;
import com.ecommerce.orderservice.payload.InventoryRequest;
import com.ecommerce.orderservice.payload.InventoryResponse;
import com.ecommerce.orderservice.payload.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "product-service",
        url = "${product.service.url}",
        configuration = FeignClientConfig.class
)
public interface ProductServiceClient {

    @GetMapping("/api/products/get/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    @PutMapping("/api/internal/inventory/{productId}/deduct")
    InventoryResponse deductInventory(
            @PathVariable("productId") Long productId,
            @RequestBody InventoryRequest request);

    @PutMapping("/api/internal/inventory/{productId}/restore")
    InventoryResponse restoreInventory(
            @PathVariable Long productId,
            @RequestBody InventoryRequest request);

}
