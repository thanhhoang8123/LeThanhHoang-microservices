package com.atl.shipmentservice.dto;

import com.atl.shipmentservice.entity.ShipmentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ShipmentResponse(
        Long id,
        String shipmentCode,
        String trackingNumber,
        Long sourceRequestId,
        String sourceRequestCode,
        Long customerId,
        String senderName,
        String senderPhone,
        String senderAddress,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        BigDecimal declaredValue,
        BigDecimal codAmount,
        BigDecimal shippingFee,
        ShipmentStatus status,
        Instant createdAt,
        List<Parcel> parcels
) {
    public record Parcel(
            Long id,
            String description,
            String trackingCode,
            Integer quantity,
            Integer weightGram,
            BigDecimal lengthCm,
            BigDecimal widthCm,
            BigDecimal heightCm
    ) {
    }
}
