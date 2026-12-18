package com.atl.dispatchservice.dto;

import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull(message = "Trạng thái nhiệm vụ không được để trống")
        DeliveryTaskStatus status,
        String failureReason,
        String note
) {
}
