package com.phuchai.badmintonbooking.auth.controller;

import com.phuchai.badmintonbooking.auth.dto.UpdateRoleRequest;
import com.phuchai.badmintonbooking.auth.dto.UserResponse;
import com.phuchai.badmintonbooking.auth.service.UserAdminService;
import com.phuchai.badmintonbooking.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserAdminService userAdminService;

    @PutMapping("/{id}/role")
    public ApiResponse<UserResponse> updateRole(Authentication authentication,
                                                @PathVariable Long id,
                                                @Valid @RequestBody UpdateRoleRequest request) {
        return ApiResponse.ok("Đã cập nhật vai trò",
                userAdminService.updateRole(authentication.getName(), id, request.role()));
    }
}

