package com.atl.shippingrequestservice.controller;

import com.atl.shippingrequestservice.messaging.demo.EmailDemoMessage;
import com.atl.shippingrequestservice.messaging.demo.RabbitDemoProducer;
import com.atl.shippingrequestservice.service.Lab04AsyncDemoService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("lab4-demo")
@RequestMapping("/api/demo")
public class Lab04DemoController {
    private final Lab04AsyncDemoService asyncDemoService;
    private final RabbitDemoProducer rabbitDemoProducer;

    public Lab04DemoController(Lab04AsyncDemoService asyncDemoService, RabbitDemoProducer rabbitDemoProducer) {
        this.asyncDemoService = asyncDemoService;
        this.rabbitDemoProducer = rabbitDemoProducer;
    }

    @PostMapping("/order/synchronous")
    public String synchronousOrder() throws InterruptedException {
        System.out.printf("Request Thread (sync): %s%n", Thread.currentThread().getName());
        Thread.sleep(1000);
        asyncDemoService.sendEmailSynchronously();
        return "Đã xử lý đơn demo đồng bộ";
    }

    @PostMapping("/order/asynchronous")
    public String asynchronousOrder() throws InterruptedException {
        System.out.printf("Request Thread (async): %s%n", Thread.currentThread().getName());
        Thread.sleep(1000);
        asyncDemoService.sendEmailAsynchronously();
        return "Đã xử lý đơn demo; email đang chạy nền";
    }

    @PostMapping(value = "/message/string", consumes = MediaType.TEXT_PLAIN_VALUE)
    public String sendString(@RequestBody String message) {
        if (message == null || message.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Message must not be blank");
        }
        rabbitDemoProducer.sendString(message);
        return "Message String đã được gửi vào RabbitMQ";
    }

    @PostMapping("/message/json")
    public String sendJson(@Valid @RequestBody EmailDemoMessage message) {
        rabbitDemoProducer.sendJson(message);
        return "Message JSON đã được gửi vào RabbitMQ";
    }
}
