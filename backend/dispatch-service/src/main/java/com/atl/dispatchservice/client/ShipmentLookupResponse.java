package com.atl.dispatchservice.client;

public record ShipmentLookupResponse(
        Long id,
        String shipmentCode,
        String trackingNumber,
        Long sourceRequestId,
        String status
) {
}
