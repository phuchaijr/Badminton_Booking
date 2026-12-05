package com.phuchai.badmintonbooking.court.service;


import com.phuchai.badmintonbooking.common.dto.PageResponse;
import com.phuchai.badmintonbooking.court.dto.VenueDetailResponse;
import com.phuchai.badmintonbooking.court.dto.VenueRequest;
import com.phuchai.badmintonbooking.court.dto.VenueResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VenueService {

    VenueResponse create(String ownerEmail, VenueRequest request);

    VenueResponse update(String email, Long venueId, VenueRequest request);

    void deactivate(String email, Long venueId);

    /**
     * Công khai: chỉ cơ sở đang hoạt động.
     */
    VenueDetailResponse getDetail(Long venueId);

    /**
     * Công khai: tìm theo thành phố và từ khóa (tên/địa chỉ), có phân trang.
     */
    PageResponse<VenueResponse> search(String city, String keyword, Pageable pageable);

    /**
     * Các cơ sở của chủ sân đang đăng nhập (kể cả đã ngừng hoạt động).
     */
    List<VenueResponse> listMine(String ownerEmail);
}
