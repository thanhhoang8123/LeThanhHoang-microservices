package com.atl.shipmentservice.messaging;

import com.atl.contract.shipping.ShipmentCreatedEvent;
import com.atl.contract.shipping.ShippingRequestAcceptedEvent;
import com.atl.shipmentservice.service.ShipmentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("lab4-demo")
public class ShippingRequestAcceptedListener {
    private final ShipmentService shipmentService;
    private final RabbitTemplate rabbitTemplate;

    public ShippingRequestAcceptedListener(ShipmentService shipmentService, RabbitTemplate rabbitTemplate) {
        this.shipmentService = shipmentService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = MessagingContract.SHIPPING_REQUEST_ACCEPTED_QUEUE)
    public void receive(ShippingRequestAcceptedEvent event) {
        ShipmentCreatedEvent created = shipmentService.createFromAcceptedRequest(event);
        rabbitTemplate.convertAndSend(MessagingContract.EXCHANGE, MessagingContract.SHIPMENT_CREATED, created);
    }
}
