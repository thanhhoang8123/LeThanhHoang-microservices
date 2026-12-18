package com.atl.contract.shipping;

import java.time.Instant;
import java.util.UUID;

public record DeliveryStatusUpdatedEvent(
        UUID eventId,
        String shipmentCode,
        String trackingNumber,
        Long driverId,
        String taskStatus,
        String failureReason,
        Instant occurredAt
) {
}
