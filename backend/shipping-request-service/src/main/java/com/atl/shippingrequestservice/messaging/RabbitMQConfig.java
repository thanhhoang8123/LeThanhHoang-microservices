package com.atl.shippingrequestservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@Profile("lab4-demo")
public class RabbitMQConfig {
    @Bean
    DirectExchange lab04DemoExchange() {
        return new DirectExchange(MessagingContract.DEMO_EXCHANGE, true, false);
    }

    @Bean
    Queue demoStringQueue() {
        return new Queue(MessagingContract.DEMO_STRING_QUEUE, true);
    }

    @Bean
    Queue demoJsonQueue() {
        return new Queue(MessagingContract.DEMO_JSON_QUEUE, true);
    }

    @Bean
    Binding demoStringBinding(@Qualifier("demoStringQueue") Queue demoStringQueue,
                              @Qualifier("lab04DemoExchange") DirectExchange lab04DemoExchange) {
        return BindingBuilder.bind(demoStringQueue).to(lab04DemoExchange).with(MessagingContract.DEMO_STRING_QUEUE);
    }

    @Bean
    Binding demoJsonBinding(@Qualifier("demoJsonQueue") Queue demoJsonQueue,
                            @Qualifier("lab04DemoExchange") DirectExchange lab04DemoExchange) {
        return BindingBuilder.bind(demoJsonQueue).to(lab04DemoExchange).with(MessagingContract.DEMO_JSON_QUEUE);
    }

    @Bean
    JacksonJsonMessageConverter rabbitJsonMessageConverter() {
        return new JacksonJsonMessageConverter(
                JsonMapper.builder().findAndAddModules().build(),
                "com.atl.shippingrequestservice.messaging.demo");
    }
}
