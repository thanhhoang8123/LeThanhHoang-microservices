package com.atl.shippingrequestservice.controller;

import com.atl.shippingrequestservice.service.Lab04AsyncDemoService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("lab4-demo")
@RequestMapping("/api/demo")
public class Lab04DemoController {
    private final Lab04AsyncDemoService asyncDemoService;

    public Lab04DemoController(Lab04AsyncDemoService asyncDemoService) {
        this.asyncDemoService = asyncDemoService;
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
}
