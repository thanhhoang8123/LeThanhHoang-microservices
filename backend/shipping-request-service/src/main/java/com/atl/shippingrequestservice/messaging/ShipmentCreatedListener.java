package com.atl.shippingrequestservice.messaging;

import com.atl.contract.shipping.ShipmentCreatedEvent;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab4-demo")
public class ShipmentCreatedListener {
    private final ShippingRequestService shippingRequestService;

    public ShipmentCreatedListener(ShippingRequestService shippingRequestService) {
        this.shippingRequestService = shippingRequestService;
    }

    @RabbitListener(queues = MessagingContract.SHIPMENT_CREATED_QUEUE)
    public void receive(ShipmentCreatedEvent event) {
        shippingRequestService.attachShipment(event.requestId(), event.shipmentId());
    }
}
