package com.example.prif233.model;

/**
 * Order status enum matching the backend
 */
public enum OrderStatus {
    PENDING,
    SEEN_BY_STAFF,
    IN_DELIVERY,
    DELIVERED,
    COMPLETED;
    
    public String getDisplayName() {
        switch (this) {
            case PENDING:
                return "Pending";
            case SEEN_BY_STAFF:
                return "Being Prepared";
            case IN_DELIVERY:
                return "Out for Delivery";
            case DELIVERED:
                return "Delivered";
            case COMPLETED:
                return "Completed";
            default:
                return name();
        }
    }
    
    public boolean canCancel() {
        return this == PENDING;
    }
    
    public boolean canChat() {
        return this != COMPLETED;
    }
    
    public boolean canReview() {
        return this == DELIVERED || this == COMPLETED;
    }
}
