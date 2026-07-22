package com.ecommerce.notificationservice.enums;

public enum NotificationStatusEnum {

    PENDING("Pending"),

    SENT("Sent"),

    FAILED("Failed");

    private final String displayName;

    NotificationStatusEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
