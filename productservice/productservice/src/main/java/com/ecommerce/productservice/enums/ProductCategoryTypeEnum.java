package com.ecommerce.productservice.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ProductCategoryTypeEnum {

    ELECTRONICS("Electronics"),
    FASHION("Fashion"),
    HOME_AND_KITCHEN("Home & Kitchen"),
    BOOKS("Books"),
    GROCERY("Grocery"),
    BEAUTY("Beauty"),
    SPORTS("Sports"),
    TOYS("Toys"),
    AUTOMOTIVE("Automotive"),
    HEALTH("Health"),
    PET_SUPPLIES("Pet Supplies");

    private final String displayName;

}
