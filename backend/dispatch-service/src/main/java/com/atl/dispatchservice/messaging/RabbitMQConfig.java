package com.atl.dispatchservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {
    @Bean
    TopicExchange atlShippingEventsExchange() {
        return new TopicExchange(MessagingContract.EXCHANGE, true, false);
    }

    @Bean
    Queue dispatchPickupQueue() {
        return QueueBuilder.durable(MessagingContract.DISPATCH_PICKUP_QUEUE)
                .deadLetterExchange(MessagingContract.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingContract.DISPATCH_PICKUP_DEAD_QUEUE)
                .build();
    }

    @Bean
    Binding dispatchPickupBinding(@Qualifier("dispatchPickupQueue") Queue dispatchPickupQueue,
                                  TopicExchange atlShippingEventsExchange) {
        return BindingBuilder.bind(dispatchPickupQueue)
                .to(atlShippingEventsExchange)
                .with(MessagingContract.SHIPMENT_CREATED);
    }

    @Bean
    DirectExchange shippingDeadLetterExchange() {
        return new DirectExchange(MessagingContract.DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue dispatchPickupDeadQueue() {
        return new Queue(MessagingContract.DISPATCH_PICKUP_DEAD_QUEUE, true);
    }

    @Bean
    Binding dispatchPickupDeadBinding(@Qualifier("dispatchPickupDeadQueue") Queue dispatchPickupDeadQueue,
                                      DirectExchange shippingDeadLetterExchange) {
        return BindingBuilder.bind(dispatchPickupDeadQueue)
                .to(shippingDeadLetterExchange)
                .with(MessagingContract.DISPATCH_PICKUP_DEAD_QUEUE);
    }

    @Bean
    Queue dispatchPendingAlertsQueue() {
        return new Queue(MessagingContract.DISPATCH_PENDING_ALERTS_QUEUE, true);
    }

    @Bean
    Binding dispatchPendingAlertsBinding(@Qualifier("dispatchPendingAlertsQueue") Queue dispatchPendingAlertsQueue,
                                         TopicExchange atlShippingEventsExchange) {
        return BindingBuilder.bind(dispatchPendingAlertsQueue)
                .to(atlShippingEventsExchange)
                .with(MessagingContract.DISPATCH_PENDING_SUMMARY);
    }

    @Bean
    JacksonJsonMessageConverter rabbitJsonMessageConverter() {
        return new JacksonJsonMessageConverter(
                JsonMapper.builder().findAndAddModules().build(),
                "com.atl.contract.shipping");
    }
}
