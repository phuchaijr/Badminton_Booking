package com.phuchai.badmintonbooking.court.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Một sân cầu lông cụ thể trong cơ sở (ví dụ "Sân 1"). Đây là đơn vị được đặt.
 */
@Entity
@Table(name = "courts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CourtStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Court(Venue venue, String name, CourtStatus status) {
        this.venue = venue;
        this.name = name;
        this.status = status == null ? CourtStatus.ACTIVE : status;
    }

    /**
     * Cập nhật tên và trạng thái. status null nghĩa là giữ nguyên.
     */
    public void update(String name, CourtStatus status) {
        this.name = name;
        if (status != null) {
            this.status = status;
        }
    }
}
