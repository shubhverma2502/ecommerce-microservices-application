package com.ecommerce.productservice.service;

import com.ecommerce.productservice.payload.InventoryRequest;
import com.ecommerce.productservice.payload.InventoryResponse;
import com.ecommerce.productservice.payload.ProductRequest;
import com.ecommerce.productservice.payload.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse addProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductRequest request);

    ProductResponse getProduct(Long id);

    List<ProductResponse> getAllProducts();

    List<ProductResponse> searchProducts(String keyword);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    void deleteProduct(Long id);

    InventoryResponse updateInventory(Long productId,
                                      InventoryRequest request);

    InventoryResponse deductInventory(Long productId,
                                      InventoryRequest request);

    InventoryResponse restoreInventory(Long productId,
                                       InventoryRequest request);
}
