package com.atl.shipmentservice.dto;

import com.atl.shipmentservice.entity.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateShipmentStatusRequest(
        @NotNull(message = "Trạng thái vận đơn không được để trống")
        ShipmentStatus status
) {
}
