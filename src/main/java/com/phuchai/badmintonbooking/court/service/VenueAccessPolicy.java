package com.phuchai.badmintonbooking.court.service;

import com.phuchai.badmintonbooking.auth.entity.Role;
import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.auth.repository.UserRepository;
import com.phuchai.badmintonbooking.court.entity.Venue;
import com.phuchai.badmintonbooking.court.repository.VenueRepository;
import com.phuchai.badmintonbooking.exception.ResourceNotFoundException;
import com.phuchai.badmintonbooking.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

/**
 * Quy tắc "ai được quản lý cơ sở nào": chỉ chủ cơ sở hoặc ADMIN.
 * Tách riêng để VenueService và CourtService dùng chung, không lặp lại logic.
 */
@Component
@RequiredArgsConstructor
public class VenueAccessPolicy {

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;

    public Venue loadManageableVenue(String email, Long venueId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Không xác định được người dùng"));

        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cơ sở"));

        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isAdmin && !venue.isOwnedBy(user.getId())) {
            throw new AccessDeniedException("Bạn không phải chủ của cơ sở này");
        }
        return venue;
    }
}
