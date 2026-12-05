package com.phuchai.badmintonbooking.court.repository;


import com.phuchai.badmintonbooking.court.entity.Venue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    /**
     * Nạp luôn owner để tránh lỗi lazy (open-in-view đã tắt).
     */
    @Override
    @EntityGraph(attributePaths = "owner")
    Optional<Venue> findById(Long id);

    /**
     * Tìm cơ sở đang hoạt động. city và keyword truyền chuỗi rỗng nếu không lọc.
     */
    @EntityGraph(attributePaths = "owner")
    @Query("""
            select v from Venue v
            where v.active = true
              and (:city = '' or lower(v.city) = lower(:city))
              and (:keyword = ''
                   or lower(v.name) like lower(concat('%', :keyword, '%'))
                   or lower(v.address) like lower(concat('%', :keyword, '%')))
            """)
    Page<Venue> search(@Param("city") String city,
                       @Param("keyword") String keyword,
                       Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    List<Venue> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
