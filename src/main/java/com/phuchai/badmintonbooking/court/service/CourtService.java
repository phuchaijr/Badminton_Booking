package com.phuchai.badmintonbooking.court.service;


import com.phuchai.badmintonbooking.court.dto.CourtRequest;
import com.phuchai.badmintonbooking.court.dto.CourtResponse;

public interface CourtService {

    CourtResponse addCourt(String email, Long venueId, CourtRequest request);

    CourtResponse updateCourt(String email, Long venueId, Long courtId, CourtRequest request);
}
