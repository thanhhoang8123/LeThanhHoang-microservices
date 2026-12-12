package com.atl.contract.shipping;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ShippingRequestAcceptedEvent(
        UUID eventId,
        Long requestId,
        String requestCode,
        Instant acceptedAt,
        Long customerId,
        String senderName,
        String senderPhone,
        String senderAddress,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        BigDecimal declaredValue,
        BigDecimal codAmount,
        BigDecimal estimatedFee,
        List<Parcel> parcels
) {
    public record Parcel(
            String description,
            Integer quantity,
            Integer weightGram,
            BigDecimal lengthCm,
            BigDecimal widthCm,
            BigDecimal heightCm
    ) {
    }
}
