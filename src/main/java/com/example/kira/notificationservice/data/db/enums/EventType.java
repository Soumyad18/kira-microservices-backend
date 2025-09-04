package com.example.kira.notificationservice.data.db.enums;

public enum EventType {
    USER_SIGNUP("user.signup"),
    ORDER_CREATED("order.created"),
    ORDER_CANCELED("order.canceled"),
    ORDER_SHIPPED("order.shipped"),
    ORDER_DELIVERED("order.delivered"),
    PAYMENT_SUCCEEDED("payment.succeeded"),
    PAYMENT_FAILED("payment.failed"),
    PRODUCT_ADDED("product.added"),
    PRODUCT_REMOVED("product.removed"),
    PRODUCT_LOW_STOCK("product.low_stock"),
    SYSTEM_ALERT("system.alert");

    private final String value;

    EventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static EventType fromValue(String value) {
        for (EventType type : values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown event type: " + value);
    }
}