package com.phuchai.badmintonbooking.court.dto;

import com.phuchai.badmintonbooking.court.entity.Venue;

import java.time.LocalTime;

public record VenueResponse(Long id,
                            String name,
                            String address,
                            String district,
                            String city,
                            String phone,
                            String description,
                            LocalTime openTime,
                            LocalTime closeTime,
                            boolean active,
                            Long ownerId,
                            String ownerName) {

    public static VenueResponse from(Venue venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getAddress(),
                venue.getDistrict(),
                venue.getCity(),
                venue.getPhone(),
                venue.getDescription(),
                venue.getOpenTime(),
                venue.getCloseTime(),
                venue.isActive(),
                venue.getOwner().getId(),
                venue.getOwner().getFullName());
    }
}
