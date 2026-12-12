package com.atl.shippingrequestservice.messaging.outbox;

import com.atl.shippingrequestservice.messaging.MessagingContract;
import com.atl.contract.shipping.ShippingRequestAcceptedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.TimeUnit;

@Component
@Profile("lab4-demo")
public class OutboxPublisher {
    private final OutboxEventRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper = JsonMapper.builder().findAndAddModules().build();

    public OutboxPublisher(OutboxEventRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${app.messaging.outbox.fixed-delay-ms:1000}")
    @Transactional
    public void publishPending() {
        for (OutboxEvent event : repository.findTop100ByOrderByCreatedAtAsc()) {
            try {
                ShippingRequestAcceptedEvent payload = jsonMapper.readValue(event.getPayload(), ShippingRequestAcceptedEvent.class);
                CorrelationData correlationData = new CorrelationData(event.getEventId());
                rabbitTemplate.convertAndSend(
                        MessagingContract.EXCHANGE,
                        MessagingContract.SHIPPING_REQUEST_ACCEPTED,
                        payload,
                        correlationData);
                CorrelationData.Confirm confirm = correlationData.getFuture().get(5, TimeUnit.SECONDS);
                if (!confirm.ack() || correlationData.getReturned() != null) {
                    throw new IllegalStateException(confirm.reason() == null
                            ? "RabbitMQ did not route the event"
                            : confirm.reason());
                }
                repository.delete(event);
            } catch (Exception exception) {
                event.markFailed(exception.getMessage());
            }
        }
    }
}
