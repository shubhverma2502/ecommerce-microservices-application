package com.ecommerce.productservice.data_loader;

import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.enums.ProductCategoryTypeEnum;
import com.ecommerce.productservice.repository.ProductCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ProductCategoryDataLoader {

    private final ProductCategoryRepository productCategoryRepository;

    @Bean
    public CommandLineRunner loadProductCategories() {

        return args -> {

            for (ProductCategoryTypeEnum categoryType : ProductCategoryTypeEnum.values()) {

                productCategoryRepository.findByCategoryName(categoryType)
                        .orElseGet(() -> productCategoryRepository.save(
                                ProductCategory.builder()
                                        .categoryName(categoryType)
                                        .displayName(categoryType.getDisplayName())
                                        .active(true)
                                        .build()
                        ));
            }

            System.out.println("Product categories loaded successfully.");
        };
    }
}
