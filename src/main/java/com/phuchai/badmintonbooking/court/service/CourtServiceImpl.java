package com.phuchai.badmintonbooking.court.service;

import com.phuchai.badmintonbooking.court.dto.CourtRequest;
import com.phuchai.badmintonbooking.court.dto.CourtResponse;
import com.phuchai.badmintonbooking.court.entity.Court;
import com.phuchai.badmintonbooking.court.entity.Venue;
import com.phuchai.badmintonbooking.court.repository.CourtRepository;
import com.phuchai.badmintonbooking.exception.BadRequestException;
import com.phuchai.badmintonbooking.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourtServiceImpl implements CourtService {

    private static final String DUPLICATE_NAME_MESSAGE = "Tên sân đã tồn tại trong cơ sở này";

    private final CourtRepository courtRepository;
    private final VenueAccessPolicy accessPolicy;

    @Override
    @Transactional
    public CourtResponse addCourt(String email, Long venueId, CourtRequest request) {
        Venue venue = accessPolicy.loadManageableVenue(email, venueId);
        String name = request.name().trim();

        if (courtRepository.existsByVenueIdAndNameIgnoreCase(venueId, name)) {
            throw new BadRequestException(DUPLICATE_NAME_MESSAGE);
        }

        return CourtResponse.from(courtRepository.save(new Court(venue, name, request.status())));
    }

    @Override
    @Transactional
    public CourtResponse updateCourt(String email, Long venueId, Long courtId, CourtRequest request) {
        accessPolicy.loadManageableVenue(email, venueId);

        Court court = courtRepository.findByIdAndVenueId(courtId, venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân"));

        String newName = request.name().trim();
        boolean renamed = !court.getName().equalsIgnoreCase(newName);
        if (renamed && courtRepository.existsByVenueIdAndNameIgnoreCase(venueId, newName)) {
            throw new BadRequestException(DUPLICATE_NAME_MESSAGE);
        }

        court.update(newName, request.status());
        return CourtResponse.from(court);
    }
}
