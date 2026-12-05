package com.phuchai.badmintonbooking.auth.scheduler;

import com.phuchai.badmintonbooking.auth.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetCleanupScheduler {

    private final PasswordResetTokenRepository repository;
    private final Clock clock;

    @Scheduled(cron = "0 30 3 * * *", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void cleanExpired() {
        int deleted = repository.deleteExpired(clock.instant());
        log.info("Đã xóa {} yêu cầu quên mật khẩu hết hạn", deleted);
    }
}
