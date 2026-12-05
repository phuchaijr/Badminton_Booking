package com.phuchai.badmintonbooking.court.entity;

import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.exception.BadRequestException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalTime;

/**
 * Cơ sở của một chủ sân. Mỗi cơ sở có nhiều sân con (Court).
 */
@Entity
@Table(name = "venues")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 1000)
    private String description;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Venue(User owner, String name, String address, String district, String city,
                 String phone, String description, LocalTime openTime, LocalTime closeTime) {
        this.owner = owner;
        this.active = true;
        updateInfo(name, address, district, city, phone, description, openTime, closeTime);
    }

    public void updateInfo(String name, String address, String district, String city,
                           String phone, String description, LocalTime openTime, LocalTime closeTime) {
        if (!openTime.isBefore(closeTime)) {
            throw new BadRequestException("Giờ mở cửa phải trước giờ đóng cửa");
        }
        this.name = name;
        this.address = address;
        this.district = district;
        this.city = city;
        this.phone = phone;
        this.description = description;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    /**
     * Ngừng hoạt động (xóa mềm) để giữ lại dữ liệu đặt sân sau này.
     */
    public void deactivate() {
        this.active = false;
    }

    public boolean isOwnedBy(Long userId) {
        return owner.getId().equals(userId);
    }
}
