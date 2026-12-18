package com.atl.shipmentservice.messaging;

import com.atl.contract.shipping.DeliveryStatusUpdatedEvent;
import com.atl.shipmentservice.service.ShipmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab4-demo")
public class DeliveryStatusUpdatedListener {
    private static final Logger log = LoggerFactory.getLogger(DeliveryStatusUpdatedListener.class);
    private final ShipmentService shipmentService;

    public DeliveryStatusUpdatedListener(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @RabbitListener(queues = MessagingContract.DELIVERY_UPDATES_QUEUE)
    public void receive(DeliveryStatusUpdatedEvent event) {
        log.info("Received delivery.status-updated for shipment {} -> {}",
                event == null ? "null" : event.shipmentCode(),
                event == null ? "null" : event.taskStatus());
        shipmentService.applyDeliveryUpdate(event);
    }
}
