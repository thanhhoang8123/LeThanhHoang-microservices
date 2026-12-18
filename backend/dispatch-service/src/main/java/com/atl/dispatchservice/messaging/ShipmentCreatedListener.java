package com.atl.dispatchservice.messaging;

import com.atl.contract.shipping.ShipmentCreatedEvent;
import com.atl.dispatchservice.service.DeliveryTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentCreatedListener {
    private static final Logger log = LoggerFactory.getLogger(ShipmentCreatedListener.class);
    private final DeliveryTaskService deliveryTaskService;

    public ShipmentCreatedListener(DeliveryTaskService deliveryTaskService) {
        this.deliveryTaskService = deliveryTaskService;
    }

    @RabbitListener(queues = MessagingContract.DISPATCH_PICKUP_QUEUE)
    public void receive(ShipmentCreatedEvent event) {
        log.info("Received shipment.created event for shipment {}", event == null ? "null" : event.shipmentId());
        deliveryTaskService.createFromShipmentCreated(event);
    }
}
