package com.atl.dispatchservice.messaging;

public final class MessagingContract {
    public static final String EXCHANGE = "atl.shipping.events";
    public static final String SHIPMENT_CREATED = "shipment.created";
    public static final String DELIVERY_STATUS_UPDATED = "delivery.status-updated";
    public static final String DISPATCH_PENDING_SUMMARY = "dispatch.pending-summary";
    public static final String DISPATCH_PICKUP_QUEUE = "dispatch.pickup-assignment";
    public static final String DISPATCH_PENDING_ALERTS_QUEUE = "dispatch.pending-alerts";
    public static final String DEAD_LETTER_EXCHANGE = "atl.shipping.events.dlx";
    public static final String DISPATCH_PICKUP_DEAD_QUEUE = "dispatch.pickup-assignment.dead";

    private MessagingContract() {
    }
}
