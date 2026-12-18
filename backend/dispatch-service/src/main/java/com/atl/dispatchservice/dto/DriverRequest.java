package com.atl.dispatchservice.dto;

import com.atl.dispatchservice.entity.DriverStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DriverRequest(
        @NotBlank(message = "Tên tài xế không được để trống")
        @Size(max = 150)
        String fullName,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 20)
        String phone,
        @NotBlank(message = "Biển số xe không được để trống")
        @Size(max = 30)
        String vehiclePlate,
        @NotBlank(message = "Khu vực hoạt động không được để trống")
        @Size(max = 100)
        String zone,
        DriverStatus status
) {
}
