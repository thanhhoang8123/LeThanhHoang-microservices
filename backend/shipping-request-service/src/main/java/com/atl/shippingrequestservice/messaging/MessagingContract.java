package com.atl.shippingrequestservice.messaging;

public final class MessagingContract {
    public static final String EXCHANGE = "atl.shipping.events";
    public static final String SHIPPING_REQUEST_ACCEPTED = "shipping-request.accepted";
    public static final String SHIPMENT_CREATED = "shipment.created";
    public static final String SHIPMENT_CREATED_QUEUE = "shipping-request.shipment-created";
    public static final String DEAD_LETTER_EXCHANGE = "atl.shipping.events.dlx";
    public static final String SHIPMENT_CREATED_DEAD_QUEUE = "shipping-request.shipment-created.dead";
    public static final String DEMO_EXCHANGE = "atl.lab04.demo";
    public static final String DEMO_STRING_QUEUE = "atl.lab04.demo.string";
    public static final String DEMO_JSON_QUEUE = "atl.lab04.demo.json";

    private MessagingContract() {
    }
}
