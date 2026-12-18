package com.atl.dispatchservice.dto;

import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import java.time.Instant;

public record DeliveryTaskResponse(
        Long id,
        String taskCode,
        String shipmentCode,
        String trackingNumber,
        Long sourceRequestId,
        Long driverId,
        String driverCode,
        String driverName,
        String driverPhone,
        DeliveryTaskStatus status,
        String note,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
}
