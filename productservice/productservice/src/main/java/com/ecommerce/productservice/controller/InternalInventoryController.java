package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.payload.InventoryRequest;
import com.ecommerce.productservice.payload.InventoryResponse;
import com.ecommerce.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/inventory")
@RequiredArgsConstructor
public class InternalInventoryController {

    private final ProductService productService;

    @PutMapping("/{productId}/deduct")
    public ResponseEntity<InventoryResponse> deductInventory(
            @PathVariable Long productId,
            @RequestBody InventoryRequest request) {

        return ResponseEntity.ok(
                productService.deductInventory(productId, request));
    }


    @PutMapping("/{productId}/restore")
    public ResponseEntity<InventoryResponse> restoreInventory(
            @PathVariable Long productId,
            @RequestBody InventoryRequest request) {

        return ResponseEntity.ok(
                productService.restoreInventory(productId, request));
    }
}
