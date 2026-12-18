package com.atl.dispatchservice.entity;

public enum DeliveryTaskStatus {
    PENDING_ASSIGNMENT,
    ASSIGNED,
    PICKED_UP,
    OUT_FOR_DELIVERY,
    DELIVERED,
    FAILED_DELIVERY;

    public boolean canMoveTo(DeliveryTaskStatus next) {
        return switch (this) {
            case ASSIGNED -> next == PICKED_UP;
            case PICKED_UP -> next == OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> next == DELIVERED || next == FAILED_DELIVERY;
            default -> false;
        };
    }
}
