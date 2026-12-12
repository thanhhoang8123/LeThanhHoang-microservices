package com.atl.shipmentservice.controller;

import com.atl.shipmentservice.dto.ShipmentResponse;
import com.atl.shipmentservice.dto.UpdateShipmentStatusRequest;
import com.atl.shipmentservice.entity.ShipmentStatus;
import com.atl.shipmentservice.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("lab4-demo")
@RequestMapping("/api/v1/admin/shipments")
public class ShipmentQueryController {
    private final ShipmentService shipmentService;

    public ShipmentQueryController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @GetMapping
    public Page<ShipmentResponse> search(
            @RequestParam(required = false) ShipmentStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return shipmentService.search(status, pageable);
    }

    @GetMapping("/{id}")
    public ShipmentResponse getById(@PathVariable Long id) {
        return shipmentService.getById(id);
    }

    @GetMapping("/by-source-request/{requestId}")
    public ShipmentResponse getBySourceRequestId(@PathVariable Long requestId) {
        return shipmentService.getBySourceRequestId(requestId);
    }

    @GetMapping("/by-tracking/{trackingNumber}")
    public ShipmentResponse getByTrackingNumber(@PathVariable String trackingNumber) {
        return shipmentService.getByTrackingNumber(trackingNumber);
    }

    @PatchMapping("/{id}/status")
    public ShipmentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateShipmentStatusRequest request
    ) {
        return shipmentService.updateStatus(id, request.status());
    }
}
