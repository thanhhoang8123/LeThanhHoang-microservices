package com.atl.shippingrequestservice.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ParcelLineRequest(
        @NotBlank(message = "Mô tả kiện hàng không được để trống")
        @Size(max = 255, message = "Mô tả kiện hàng tối đa 255 ký tự")
        String description,

        @NotNull(message = "Số lượng kiện không được để trống")
        @Min(value = 1, message = "Số lượng kiện phải lớn hơn 0")
        Integer quantity,

        @Positive(message = "Khối lượng (gram) phải lớn hơn 0")
        Integer weightGram,

        @DecimalMin(value = "0.01", message = "Chiều dài (cm) phải lớn hơn 0")
        BigDecimal lengthCm,

        @DecimalMin(value = "0.01", message = "Chiều rộng (cm) phải lớn hơn 0")
        BigDecimal widthCm,

        @DecimalMin(value = "0.01", message = "Chiều cao (cm) phải lớn hơn 0")
        BigDecimal heightCm
) {
}
