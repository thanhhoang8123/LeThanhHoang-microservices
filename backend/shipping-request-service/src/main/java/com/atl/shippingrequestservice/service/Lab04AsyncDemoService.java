package com.atl.shippingrequestservice.service;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Profile("lab4-demo")
public class Lab04AsyncDemoService {
    public void sendEmailSynchronously() throws InterruptedException {
        System.out.printf("Email sync thread: %s%n", Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Email demo đồng bộ hoàn tất");
    }

    @Async
    public void sendEmailAsynchronously() {
        System.out.printf("Email async thread: %s%n", Thread.currentThread().getName());
        try {
            Thread.sleep(5000);
            System.out.println("Email demo bất đồng bộ hoàn tất");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
