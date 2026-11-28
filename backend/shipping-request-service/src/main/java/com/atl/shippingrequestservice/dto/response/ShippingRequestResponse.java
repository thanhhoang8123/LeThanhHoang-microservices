package com.atl.shippingrequestservice.dto.response;

import com.atl.shippingrequestservice.entity.ShippingRequestStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ShippingRequestResponse(
        Long id,
        String requestCode,
        Long customerId,
        String senderName,
        String senderPhone,
        String senderAddress,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        String note,
        BigDecimal declaredValue,
        BigDecimal codAmount,
        BigDecimal estimatedFee,
        ShippingRequestStatus status,
        String shipmentId,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt,
        List<ShippingRequestParcelResponse> parcels
) {
}
