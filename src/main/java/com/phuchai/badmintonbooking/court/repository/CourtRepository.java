package com.phuchai.badmintonbooking.court.repository;

import com.phuchai.badmintonbooking.court.entity.Court;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourtRepository extends JpaRepository<Court, Long> {

    List<Court> findByVenueIdOrderByNameAsc(Long venueId);

    Optional<Court> findByIdAndVenueId(Long id, Long venueId);

    boolean existsByVenueIdAndNameIgnoreCase(Long venueId, String name);
}
