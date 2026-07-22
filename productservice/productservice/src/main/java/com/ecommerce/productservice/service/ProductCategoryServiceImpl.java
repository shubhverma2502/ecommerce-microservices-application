package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.exception.CategoryNotFoundException;
import com.ecommerce.productservice.payload.ProductCategoryRequest;
import com.ecommerce.productservice.payload.ProductCategoryResponse;
import com.ecommerce.productservice.repository.ProductCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;

    public ProductCategoryServiceImpl(ProductCategoryRepository productCategoryRepository) {
        this.productCategoryRepository = productCategoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategoryResponse> getAllCategories() {

        return productCategoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductCategoryResponse getCategoryById(Long id) {

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found with id : " + id));

        return mapToResponse(category);
    }

    @Override
    public ProductCategoryResponse updateCategory(Long id,
                                                  ProductCategoryRequest request) {

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found with id : " + id));

        category.setDisplayName(request.getDisplayName());

        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        return mapToResponse(productCategoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found with id : " + id));

        category.setActive(false);

        productCategoryRepository.save(category);
    }

    private ProductCategoryResponse mapToResponse(ProductCategory category) {

        return ProductCategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getCategoryName())
                .displayName(category.getDisplayName())
                .active(category.getActive())
                .build();
    }
}
