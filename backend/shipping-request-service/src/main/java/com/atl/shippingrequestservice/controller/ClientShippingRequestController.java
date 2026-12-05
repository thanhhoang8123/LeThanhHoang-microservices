package com.atl.shippingrequestservice.controller;

import com.atl.shippingrequestservice.dto.request.CreateShippingRequestDto;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ClientShippingRequestController {

    private final ShippingRequestService shippingRequestService;

    public ClientShippingRequestController(ShippingRequestService shippingRequestService) {
        this.shippingRequestService = shippingRequestService;
    }

    @PostMapping("/shipping-requests")
    public ResponseEntity<ShippingRequestResponse> create(@Valid @RequestBody CreateShippingRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shippingRequestService.create(dto));
    }
}
