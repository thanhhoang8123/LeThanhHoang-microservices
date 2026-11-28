package com.atl.shippingrequestservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateShippingRequestDto(
        @NotNull(message = "Mã khách hàng không được để trống")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long customerId,

        @NotBlank(message = "Tên người gửi không được để trống")
        @Size(max = 150, message = "Tên người gửi tối đa 150 ký tự")
        String senderName,

        @NotBlank(message = "Số điện thoại người gửi không được để trống")
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Số điện thoại người gửi không hợp lệ")
        String senderPhone,

        @NotBlank(message = "Địa chỉ lấy hàng không được để trống")
        @Size(max = 500, message = "Địa chỉ lấy hàng tối đa 500 ký tự")
        String senderAddress,

        @NotBlank(message = "Tên người nhận không được để trống")
        @Size(max = 150, message = "Tên người nhận tối đa 150 ký tự")
        String receiverName,

        @NotBlank(message = "Số điện thoại người nhận không được để trống")
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Số điện thoại người nhận không hợp lệ")
        String receiverPhone,

        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        @Size(max = 500, message = "Địa chỉ giao hàng tối đa 500 ký tự")
        String receiverAddress,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note,

        @DecimalMin(value = "0.00", message = "Giá trị khai báo không được âm")
        BigDecimal declaredValue,

        @DecimalMin(value = "0.00", message = "Tiền COD không được âm")
        BigDecimal codAmount,

        @DecimalMin(value = "0.00", message = "Phí dự kiến không được âm")
        BigDecimal estimatedFee,

        Boolean saveAsDraft,

        @NotEmpty(message = "Yêu cầu gửi hàng phải có ít nhất 1 kiện")
        List<@Valid ParcelLineRequest> parcels
) {
}
