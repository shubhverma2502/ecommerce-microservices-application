package com.ecommerce.productservice.repository;

import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.enums.ProductCategoryTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    Optional<ProductCategory> findByCategoryName(ProductCategoryTypeEnum categoryName);
}
