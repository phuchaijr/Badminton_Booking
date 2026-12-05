package com.phuchai.badmintonbooking.court.dto;

import com.phuchai.badmintonbooking.court.entity.CourtStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourtRequest(
        @NotBlank(message = "Tên sân không được để trống")
        @Size(max = 100, message = "Tên sân tối đa 100 ký tự")
        String name,

        /** Không bắt buộc: tạo mới mặc định ACTIVE, cập nhật thì giữ nguyên nếu bỏ trống. */
        CourtStatus status
) {
}
