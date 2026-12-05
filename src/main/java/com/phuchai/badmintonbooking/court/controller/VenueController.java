package com.phuchai.badmintonbooking.court.controller;


import com.phuchai.badmintonbooking.common.dto.ApiResponse;
import com.phuchai.badmintonbooking.common.dto.PageResponse;
import com.phuchai.badmintonbooking.court.dto.VenueDetailResponse;
import com.phuchai.badmintonbooking.court.dto.VenueRequest;
import com.phuchai.badmintonbooking.court.dto.VenueResponse;
import com.phuchai.badmintonbooking.court.service.VenueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {

    private static final int MAX_PAGE_SIZE = 50;

    private final VenueService venueService;

    // ---------- Công khai ----------

    @GetMapping
    public ApiResponse<PageResponse<VenueResponse>> search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());

        return ApiResponse.ok("OK", venueService.search(city, keyword, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<VenueDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok("OK", venueService.getDetail(id));
    }

    // ---------- OWNER / ADMIN ----------

    /**
     * Cơ sở của chính mình. Đường dẫn cố định "mine" được ưu tiên hơn "/{id}".
     */
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ApiResponse<List<VenueResponse>> mine(Authentication authentication) {
        return ApiResponse.ok("OK", venueService.listMine(authentication.getName()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ApiResponse<VenueResponse> create(Authentication authentication,
                                             @Valid @RequestBody VenueRequest request) {
        return ApiResponse.ok("Tạo cơ sở thành công", venueService.create(authentication.getName(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ApiResponse<VenueResponse> update(Authentication authentication,
                                             @PathVariable Long id,
                                             @Valid @RequestBody VenueRequest request) {
        return ApiResponse.ok("Cập nhật cơ sở thành công",
                venueService.update(authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ApiResponse<Void> deactivate(Authentication authentication, @PathVariable Long id) {
        venueService.deactivate(authentication.getName(), id);
        return ApiResponse.ok("Đã ngừng hoạt động cơ sở");
    }
}
