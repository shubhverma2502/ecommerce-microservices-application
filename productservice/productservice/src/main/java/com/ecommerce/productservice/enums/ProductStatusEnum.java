package com.ecommerce.productservice.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ProductStatusEnum {

    ACTIVE("Active"),
    INACTIVE("Inactive"),
    OUT_OF_STOCK("Out Of Stock"),
    DISCONTINUED("Discontinued");

    private final String displayName;
}
