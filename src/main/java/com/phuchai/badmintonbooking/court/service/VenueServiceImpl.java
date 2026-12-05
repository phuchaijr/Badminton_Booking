package com.phuchai.badmintonbooking.court.service;

import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.auth.repository.UserRepository;
import com.phuchai.badmintonbooking.common.dto.PageResponse;
import com.phuchai.badmintonbooking.court.dto.CourtResponse;
import com.phuchai.badmintonbooking.court.dto.VenueDetailResponse;
import com.phuchai.badmintonbooking.court.dto.VenueRequest;
import com.phuchai.badmintonbooking.court.dto.VenueResponse;
import com.phuchai.badmintonbooking.court.entity.Venue;
import com.phuchai.badmintonbooking.court.repository.CourtRepository;
import com.phuchai.badmintonbooking.court.repository.VenueRepository;
import com.phuchai.badmintonbooking.exception.ResourceNotFoundException;
import com.phuchai.badmintonbooking.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private final VenueRepository venueRepository;
    private final CourtRepository courtRepository;
    private final UserRepository userRepository;
    private final VenueAccessPolicy accessPolicy;

    @Override
    @Transactional
    public VenueResponse create(String ownerEmail, VenueRequest request) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new UnauthorizedException("Không xác định được người dùng"));

        Venue venue = new Venue(
                owner,
                request.name().trim(),
                request.address().trim(),
                trimToNull(request.district()),
                request.city().trim(),
                request.phone().trim(),
                trimToNull(request.description()),
                request.openTime(),
                request.closeTime());

        return VenueResponse.from(venueRepository.save(venue));
    }

    @Override
    @Transactional
    public VenueResponse update(String email, Long venueId, VenueRequest request) {
        Venue venue = accessPolicy.loadManageableVenue(email, venueId);

        venue.updateInfo(
                request.name().trim(),
                request.address().trim(),
                trimToNull(request.district()),
                request.city().trim(),
                request.phone().trim(),
                trimToNull(request.description()),
                request.openTime(),
                request.closeTime());

        return VenueResponse.from(venue); // Hibernate tự UPDATE khi commit (dirty checking)
    }

    @Override
    @Transactional
    public void deactivate(String email, Long venueId) {
        accessPolicy.loadManageableVenue(email, venueId).deactivate();
    }

    @Override
    @Transactional(readOnly = true)
    public VenueDetailResponse getDetail(Long venueId) {
        Venue venue = venueRepository.findById(venueId)
                .filter(Venue::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cơ sở"));

        List<CourtResponse> courts = courtRepository.findByVenueIdOrderByNameAsc(venueId).stream()
                .map(CourtResponse::from)
                .toList();

        return new VenueDetailResponse(VenueResponse.from(venue), courts);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VenueResponse> search(String city, String keyword, Pageable pageable) {
        return PageResponse.from(
                venueRepository.search(nullToEmpty(city), nullToEmpty(keyword), pageable)
                        .map(VenueResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VenueResponse> listMine(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new UnauthorizedException("Không xác định được người dùng"));

        return venueRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(VenueResponse::from)
                .toList();
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
