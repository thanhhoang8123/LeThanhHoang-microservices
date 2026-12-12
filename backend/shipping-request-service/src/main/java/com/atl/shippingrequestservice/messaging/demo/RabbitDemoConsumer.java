package com.atl.shippingrequestservice.messaging.demo;

import com.atl.shippingrequestservice.messaging.MessagingContract;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab4-demo")
public class RabbitDemoConsumer {
    private final long consumerDelayMs;

    public RabbitDemoConsumer(@Value("${app.lab04.demo.consumer-delay-ms:2000}") long consumerDelayMs) {
        this.consumerDelayMs = consumerDelayMs;
    }

    @RabbitListener(queues = MessagingContract.DEMO_STRING_QUEUE)
    public void receiveString(String text) throws InterruptedException {
        System.out.printf("Lab 04 String Consumer [%s]: %s%n", Thread.currentThread().getName(), text);
        if (consumerDelayMs > 0) {
            Thread.sleep(consumerDelayMs);
        }
        System.out.printf("Lab 04 String Consumer [%s] hoàn tất xử lý%n", Thread.currentThread().getName());
    }

    @RabbitListener(queues = MessagingContract.DEMO_JSON_QUEUE)
    public void receiveJson(EmailDemoMessage message) throws InterruptedException {
        System.out.printf("Lab 04 JSON Consumer [%s]: request=%s recipient=%s message=%s%n",
                Thread.currentThread().getName(), message.requestCode(), message.recipient(), message.message());
        if (consumerDelayMs > 0) {
            Thread.sleep(consumerDelayMs);
        }
        System.out.printf("Lab 04 JSON Consumer [%s] hoàn tất xử lý request=%s%n",
                Thread.currentThread().getName(), message.requestCode());
    }
}
