package com.ecommerce.notificationservice.enums;

public enum NotificationTypeEnum {

    ORDER_CONFIRMED("Order Confirmed"),

    PAYMENT_SUCCESS("Payment Success"),

    PAYMENT_FAILED("Payment Failed"),

    ORDER_CANCELLED("Order Cancelled"),

    PAYMENT_REFUNDED("Payment Refunded");

    private final String displayName;

    NotificationTypeEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
