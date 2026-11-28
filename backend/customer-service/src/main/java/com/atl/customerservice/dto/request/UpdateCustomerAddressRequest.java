package com.atl.customerservice.dto.request;

import com.atl.customerservice.entity.AddressType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerAddressRequest(
        @NotBlank(message = "Tên người liên hệ không được để trống")
        @Size(max = 150, message = "Tên người liên hệ tối đa 150 ký tự")
        String recipientName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Số điện thoại không hợp lệ")
        String phone,

        @NotBlank(message = "Tỉnh/Thành phố không được để trống")
        @Size(max = 100, message = "Tỉnh/Thành phố tối đa 100 ký tự")
        String province,

        @Size(max = 100, message = "Quận/Huyện tối đa 100 ký tự")
        String district,

        @Size(max = 100, message = "Phường/Xã tối đa 100 ký tự")
        String ward,

        @NotBlank(message = "Địa chỉ chi tiết không được để trống")
        @Size(max = 255, message = "Địa chỉ chi tiết tối đa 255 ký tự")
        String addressLine,

        AddressType addressType,

        Boolean isDefault
) {
}
