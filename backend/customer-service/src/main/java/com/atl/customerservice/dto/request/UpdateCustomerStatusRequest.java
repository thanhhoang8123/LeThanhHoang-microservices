package com.atl.customerservice.dto.request;

import com.atl.customerservice.entity.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCustomerStatusRequest(
        @NotNull(message = "Trạng thái không được để trống")
        CustomerStatus status
) {
}
