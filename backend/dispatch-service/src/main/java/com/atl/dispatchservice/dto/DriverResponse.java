package com.atl.dispatchservice.dto;

import com.atl.dispatchservice.entity.DriverStatus;
import java.time.Instant;

public record DriverResponse(
        Long id,
        String driverCode,
        String fullName,
        String phone,
        String vehiclePlate,
        String zone,
        DriverStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
