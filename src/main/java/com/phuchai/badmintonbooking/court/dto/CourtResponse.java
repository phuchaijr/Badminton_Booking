package com.phuchai.badmintonbooking.court.dto;

import com.phuchai.badmintonbooking.court.entity.Court;

public record CourtResponse(Long id, String name, String status) {

    public static CourtResponse from(Court court) {
        return new CourtResponse(court.getId(), court.getName(), court.getStatus().name());
    }
}
