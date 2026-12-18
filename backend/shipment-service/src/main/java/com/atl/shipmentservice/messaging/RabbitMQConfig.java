package com.atl.shipmentservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Qualifier;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@Profile("lab4-demo")
public class RabbitMQConfig {
    @Bean
    TopicExchange atlShippingEventsExchange() {
        return new TopicExchange(MessagingContract.EXCHANGE, true, false);
    }

    @Bean
    Queue shippingRequestAcceptedQueue() {
        return QueueBuilder.durable(MessagingContract.SHIPPING_REQUEST_ACCEPTED_QUEUE)
                .deadLetterExchange(MessagingContract.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingContract.SHIPPING_REQUEST_ACCEPTED_DEAD_QUEUE)
                .build();
    }

    @Bean
    Binding shippingRequestAcceptedBinding(@Qualifier("shippingRequestAcceptedQueue") Queue shippingRequestAcceptedQueue,
                                           TopicExchange atlShippingEventsExchange) {
        return BindingBuilder.bind(shippingRequestAcceptedQueue)
                .to(atlShippingEventsExchange)
                .with(MessagingContract.SHIPPING_REQUEST_ACCEPTED);
    }

    @Bean
    DirectExchange shippingDeadLetterExchange() {
        return new DirectExchange(MessagingContract.DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue shippingRequestAcceptedDeadQueue() {
        return new Queue(MessagingContract.SHIPPING_REQUEST_ACCEPTED_DEAD_QUEUE, true);
    }

    @Bean
    Binding shippingRequestAcceptedDeadBinding(@Qualifier("shippingRequestAcceptedDeadQueue") Queue shippingRequestAcceptedDeadQueue,
                                               DirectExchange shippingDeadLetterExchange) {
        return BindingBuilder.bind(shippingRequestAcceptedDeadQueue)
                .to(shippingDeadLetterExchange)
                .with(MessagingContract.SHIPPING_REQUEST_ACCEPTED_DEAD_QUEUE);
    }

    @Bean
    Queue deliveryUpdatesQueue() {
        return QueueBuilder.durable(MessagingContract.DELIVERY_UPDATES_QUEUE)
                .deadLetterExchange(MessagingContract.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingContract.DELIVERY_UPDATES_DEAD_QUEUE)
                .build();
    }

    @Bean
    Binding deliveryUpdatesBinding(@Qualifier("deliveryUpdatesQueue") Queue deliveryUpdatesQueue,
                                   TopicExchange atlShippingEventsExchange) {
        return BindingBuilder.bind(deliveryUpdatesQueue)
                .to(atlShippingEventsExchange)
                .with(MessagingContract.DELIVERY_STATUS_UPDATED);
    }

    @Bean
    Queue deliveryUpdatesDeadQueue() {
        return new Queue(MessagingContract.DELIVERY_UPDATES_DEAD_QUEUE, true);
    }

    @Bean
    Binding deliveryUpdatesDeadBinding(@Qualifier("deliveryUpdatesDeadQueue") Queue deliveryUpdatesDeadQueue,
                                       DirectExchange shippingDeadLetterExchange) {
        return BindingBuilder.bind(deliveryUpdatesDeadQueue)
                .to(shippingDeadLetterExchange)
                .with(MessagingContract.DELIVERY_UPDATES_DEAD_QUEUE);
    }

    @Bean
    JacksonJsonMessageConverter rabbitJsonMessageConverter() {
        return new JacksonJsonMessageConverter(
                JsonMapper.builder().findAndAddModules().build(),
                "com.atl.contract.shipping");
    }

}
