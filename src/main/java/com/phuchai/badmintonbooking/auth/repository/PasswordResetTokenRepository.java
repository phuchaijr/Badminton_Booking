package com.phuchai.badmintonbooking.auth.repository;

import com.phuchai.badmintonbooking.auth.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<PasswordResetToken> findByResetTokenHash(String resetTokenHash);

    /**
     * Xóa mọi yêu cầu cũ của user trước khi tạo yêu cầu mới.
     */
    @Modifying
    @Query("delete from PasswordResetToken t where t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    /**
     * Xóa các bản ghi mà cả OTP lẫn resetToken đều đã hết hạn.
     */
    @Modifying
    @Query("""
            delete from PasswordResetToken t
            where t.otpExpiresAt < :now
              and (t.resetTokenExpiresAt is null or t.resetTokenExpiresAt < :now)
            """)
    int deleteExpired(@Param("now") Instant now);
}
