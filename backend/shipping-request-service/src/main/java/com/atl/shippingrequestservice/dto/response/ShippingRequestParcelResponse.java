package com.atl.shippingrequestservice.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ShippingRequestParcelResponse(
        Long id,
        Long requestId,
        String description,
        Integer quantity,
        Integer weightGram,
        BigDecimal lengthCm,
        BigDecimal widthCm,
        BigDecimal heightCm,
        Instant createdAt
) {
}
