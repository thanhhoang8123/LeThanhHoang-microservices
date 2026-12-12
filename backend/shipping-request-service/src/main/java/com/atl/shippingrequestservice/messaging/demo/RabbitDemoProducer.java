package com.atl.shippingrequestservice.messaging.demo;

import com.atl.shippingrequestservice.messaging.MessagingContract;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab4-demo")
public class RabbitDemoProducer {
    private final RabbitTemplate rabbitTemplate;

    public RabbitDemoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendString(String text) {
        rabbitTemplate.convertAndSend(MessagingContract.DEMO_EXCHANGE, MessagingContract.DEMO_STRING_QUEUE, text);
    }

    public void sendJson(EmailDemoMessage message) {
        rabbitTemplate.convertAndSend(MessagingContract.DEMO_EXCHANGE, MessagingContract.DEMO_JSON_QUEUE, message);
    }
}
