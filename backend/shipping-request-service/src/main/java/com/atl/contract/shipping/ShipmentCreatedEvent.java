package com.atl.contract.shipping;

import java.time.Instant;
import java.util.UUID;

public record ShipmentCreatedEvent(
        UUID eventId,
        Long requestId,
        String shipmentId,
        String trackingNumber,
        Instant createdAt
) {
}
