package com.atl.shipmentservice.controller;

import com.atl.shipmentservice.dto.ShipmentResponse;
import com.atl.shipmentservice.service.ShipmentService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("lab4-demo")
@RequestMapping("/api/v1/admin/shipments")
public class ShipmentQueryController {
    private final ShipmentService shipmentService;

    public ShipmentQueryController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @GetMapping("/by-source-request/{requestId}")
    public ShipmentResponse getBySourceRequestId(@PathVariable Long requestId) {
        return shipmentService.getBySourceRequestId(requestId);
    }
}
