package com.atl.shipmentservice.messaging;

public final class MessagingContract {
    public static final String EXCHANGE = "atl.shipping.events";
    public static final String SHIPPING_REQUEST_ACCEPTED = "shipping-request.accepted";
    public static final String SHIPMENT_CREATED = "shipment.created";
    public static final String DELIVERY_STATUS_UPDATED = "delivery.status-updated";
    public static final String SHIPPING_REQUEST_ACCEPTED_QUEUE = "shipment.shipping-request-accepted";
    public static final String DELIVERY_UPDATES_QUEUE = "shipment.delivery-updates";
    public static final String DEAD_LETTER_EXCHANGE = "atl.shipping.events.dlx";
    public static final String SHIPPING_REQUEST_ACCEPTED_DEAD_QUEUE = "shipment.shipping-request-accepted.dead";
    public static final String DELIVERY_UPDATES_DEAD_QUEUE = "shipment.delivery-updates.dead";

    private MessagingContract() {
    }
}
