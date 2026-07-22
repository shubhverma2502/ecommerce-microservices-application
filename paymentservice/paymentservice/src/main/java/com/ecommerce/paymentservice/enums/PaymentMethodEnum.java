package com.ecommerce.paymentservice.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum PaymentMethodEnum {

    CARD("Card"),
    UPI("UPI"),
    NET_BANKING("Net Banking"),
    WALLET("Wallet"),
    CASH_ON_DELIVERY("Cash On Delivery");

    private final String displayName;

}
