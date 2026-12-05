package com.phuchai.badmintonbooking.court.dto;

import java.util.List;

/** Chi tiết một cơ sở kèm danh sách sân con. */
public record VenueDetailResponse(VenueResponse venue, List<CourtResponse> courts) {
}
