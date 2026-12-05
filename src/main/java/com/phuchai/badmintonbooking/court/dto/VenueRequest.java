package com.phuchai.badmintonbooking.court.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record VenueRequest(
        @NotBlank(message = "Tên cơ sở không được để trống")
        @Size(max = 150, message = "Tên cơ sở tối đa 150 ký tự")
        String name,

        @NotBlank(message = "Địa chỉ không được để trống")
        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @Size(max = 100, message = "Quận/huyện tối đa 100 ký tự")
        String district,

        @NotBlank(message = "Thành phố không được để trống")
        @Size(max = 100, message = "Thành phố tối đa 100 ký tự")
        String city,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^(0|\\+84)\\d{9}$", message = "Số điện thoại không hợp lệ")
        String phone,

        @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
        String description,

        @NotNull(message = "Giờ mở cửa không được để trống")
        LocalTime openTime,

        @NotNull(message = "Giờ đóng cửa không được để trống")
        LocalTime closeTime
) {
}
