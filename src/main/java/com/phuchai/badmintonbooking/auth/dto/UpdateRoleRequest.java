package com.phuchai.badmintonbooking.auth.dto;

import com.phuchai.badmintonbooking.auth.entity.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Vai trò không được để trống")
        Role role) {
}
