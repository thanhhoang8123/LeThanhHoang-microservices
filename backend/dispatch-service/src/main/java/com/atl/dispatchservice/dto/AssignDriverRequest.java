package com.atl.dispatchservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignDriverRequest(
        @NotNull(message = "ID tài xế không được để trống")
        @Positive(message = "ID tài xế phải lớn hơn 0")
        Long driverId,
        String note
) {
}
