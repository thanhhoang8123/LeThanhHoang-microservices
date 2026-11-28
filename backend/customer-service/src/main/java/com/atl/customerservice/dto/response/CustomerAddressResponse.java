package com.atl.customerservice.dto.response;

import com.atl.customerservice.entity.AddressType;

import java.time.Instant;

public record CustomerAddressResponse(
        Long id,
        Long customerId,
        String recipientName,
        String phone,
        String province,
        String district,
        String ward,
        String addressLine,
        AddressType addressType,
        boolean isDefault,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {
}
