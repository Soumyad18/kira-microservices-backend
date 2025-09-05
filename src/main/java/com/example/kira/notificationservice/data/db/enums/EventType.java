package com.example.kira.notificationservice.data.db.enums;

public enum EventType {
    // Customer Events
    CUSTOMER_REGISTRATION("customer.registration"),
    CUSTOMER_LOGIN("customer.login"),
    
    // Vendor Events
    VENDOR_REGISTRATION("vendor.registration"),
    VENDOR_APPROVED("vendor.approved"),
    VENDOR_REJECTED("vendor.rejected"),
    
    // Order Events (Customer-focused)
    ORDER_CREATED("order.created"),
    ORDER_CANCELED("order.canceled"),
    ORDER_SHIPPED("order.shipped"),
    ORDER_DELIVERED("order.delivered"),
    
    // Payment Events
    PAYMENT_SUCCEEDED("payment.succeeded"),
    PAYMENT_FAILED("payment.failed"),
    
    // Product Events (Vendor-focused)
    PRODUCT_ADDED("product.added"),
    PRODUCT_REMOVED("product.removed"),
    PRODUCT_LOW_STOCK("product.low_stock"),
    
    // Admin/System Events
    SYSTEM_ALERT("system.alert"),
    ADMIN_NOTIFICATION("admin.notification");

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