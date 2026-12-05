package com.phuchai.badmintonbooking.config;

import com.phuchai.badmintonbooking.auth.entity.Role;
import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.full-name:Administrator}")
    private String fullName;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.info("Chưa cấu hình ADMIN_EMAIL/ADMIN_PASSWORD, bỏ qua tạo admin");
            return;
        }
        if (password.length() < 8) {
            log.warn("ADMIN_PASSWORD quá ngắn (tối thiểu 8 ký tự), bỏ qua tạo admin");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            return;
        }

        userRepository.save(User.builder()
                .fullName(fullName)
                .email(normalizedEmail)
                .phone("0000000000")
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .build());
        log.info("Đã tạo tài khoản ADMIN: {}", normalizedEmail);
    }
}
