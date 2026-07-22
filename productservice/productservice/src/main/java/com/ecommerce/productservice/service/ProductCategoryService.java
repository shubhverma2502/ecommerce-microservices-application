package com.ecommerce.productservice.service;

import com.ecommerce.productservice.payload.ProductCategoryRequest;
import com.ecommerce.productservice.payload.ProductCategoryResponse;

import java.util.List;

public interface ProductCategoryService {

    List<ProductCategoryResponse> getAllCategories();

    ProductCategoryResponse getCategoryById(Long id);

    ProductCategoryResponse updateCategory(Long id,
                                           ProductCategoryRequest productCategoryRequest);

    void deleteCategory(Long id);
}
