package com.atl.shippingrequestservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ShippingRequestServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShippingRequestServiceApplication.class, args);
	}

}
