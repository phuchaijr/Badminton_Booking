package com.phuchai.badmintonbooking.court.controller;

import com.phuchai.badmintonbooking.common.dto.ApiResponse;
import com.phuchai.badmintonbooking.court.dto.CourtRequest;
import com.phuchai.badmintonbooking.court.dto.CourtResponse;
import com.phuchai.badmintonbooking.court.service.CourtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Quản lý sân con trong một cơ sở. Chỉ chủ cơ sở hoặc ADMIN.
 */
@RestController
@RequestMapping("/api/venues/{venueId}/courts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','ADMIN')")
public class CourtController {

    private final CourtService courtService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CourtResponse> add(Authentication authentication,
                                          @PathVariable Long venueId,
                                          @Valid @RequestBody CourtRequest request) {
        return ApiResponse.ok("Thêm sân thành công",
                courtService.addCourt(authentication.getName(), venueId, request));
    }

    @PutMapping("/{courtId}")
    public ApiResponse<CourtResponse> update(Authentication authentication,
                                             @PathVariable Long venueId,
                                             @PathVariable Long courtId,
                                             @Valid @RequestBody CourtRequest request) {
        return ApiResponse.ok("Cập nhật sân thành công",
                courtService.updateCourt(authentication.getName(), venueId, courtId, request));
    }
}
