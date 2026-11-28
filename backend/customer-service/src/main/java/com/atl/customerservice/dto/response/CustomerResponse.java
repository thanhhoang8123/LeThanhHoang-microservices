package com.atl.customerservice.dto.response;

import com.atl.customerservice.entity.CustomerStatus;
import com.atl.customerservice.entity.CustomerType;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String customerCode,
        CustomerType customerType,
        String fullName,
        String businessName,
        String phone,
        String email,
        String taxCode,
        CustomerStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
