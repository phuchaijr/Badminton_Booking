package com.phuchai.badmintonbooking.auth.service;

import com.phuchai.badmintonbooking.auth.dto.*;
import com.phuchai.badmintonbooking.auth.entity.PasswordResetToken;
import com.phuchai.badmintonbooking.auth.entity.Role;
import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.auth.repository.PasswordResetTokenRepository;
import com.phuchai.badmintonbooking.auth.repository.UserRepository;
import com.phuchai.badmintonbooking.common.util.TokenUtils;
import com.phuchai.badmintonbooking.config.OtpProperties;
import com.phuchai.badmintonbooking.exception.BadRequestException;
import com.phuchai.badmintonbooking.exception.ResourceNotFoundException;
import com.phuchai.badmintonbooking.exception.UnauthorizedException;
import com.phuchai.badmintonbooking.mail.EmailService;
import com.phuchai.badmintonbooking.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int OTP_LENGTH = 6;
    private static final String INVALID_OTP_MESSAGE = "Mã xác thực không đúng hoặc đã hết hạn";
    private static final String INVALID_RESET_SESSION_MESSAGE =
            "Phiên đặt lại mật khẩu không hợp lệ hoặc đã hết hạn";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final OtpProperties otpProperties;
    private final Clock clock;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email đã được đăng ký");
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .phone(request.phone().trim())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Email hoặc mật khẩu không đúng"));

        return LoginResponse.of(
                jwtService.generateAccessToken(user),
                jwtService.getAccessExpirationSeconds(),
                UserResponse.from(user));
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.email());
        Instant now = clock.instant();

        userRepository.findByEmail(email)
                .filter(User::isEnabled)
                .ifPresent(user -> {
                    Optional<PasswordResetToken> latest =
                            passwordResetTokenRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId());
                    Duration cooldown = Duration.ofSeconds(otpProperties.resendCooldownSeconds());
                    if (latest.isPresent() && latest.get().isCreatedWithin(cooldown, now)) {
                        log.info("Bỏ qua yêu cầu OTP vì còn trong thời gian chờ: {}", email);
                        return;
                    }

                    String otp = TokenUtils.generateNumericOtp(OTP_LENGTH);

                    // Yêu cầu mới thay thế yêu cầu cũ. OTP chỉ có 1 triệu khả năng nên dùng BCrypt (chậm).
                    passwordResetTokenRepository.deleteByUserId(user.getId());
                    passwordResetTokenRepository.save(new PasswordResetToken(
                            user,
                            passwordEncoder.encode(otp),
                            now.plus(Duration.ofMinutes(otpProperties.expirationMinutes()))));

                    emailService.sendOtpEmail(user.getEmail(), user.getFullName(),
                            otp, otpProperties.expirationMinutes());
                });
    }

    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {
        String email = normalizeEmail(request.email());
        Instant now = clock.instant();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(INVALID_OTP_MESSAGE));
        PasswordResetToken token = passwordResetTokenRepository
                .findFirstByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new BadRequestException(INVALID_OTP_MESSAGE));

        if (!token.isOtpUsable(now, otpProperties.maxAttempts())) {
            throw new BadRequestException(INVALID_OTP_MESSAGE);
        }
        if (!passwordEncoder.matches(request.otp(), token.getOtpHash())) {
            token.registerFailedAttempt();
            throw new BadRequestException(INVALID_OTP_MESSAGE);
        }

        String resetToken = TokenUtils.generateSecureToken();
        token.completeOtpVerification(
                TokenUtils.sha256(resetToken),
                now.plus(Duration.ofMinutes(otpProperties.resetTokenExpirationMinutes())));
        return new VerifyOtpResponse(resetToken);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }

        PasswordResetToken token = passwordResetTokenRepository
                .findByResetTokenHash(TokenUtils.sha256(request.resetToken()))
                .orElseThrow(() -> new BadRequestException(INVALID_RESET_SESSION_MESSAGE));

        if (!token.isResetTokenUsable(clock.instant())) {
            throw new BadRequestException(INVALID_RESET_SESSION_MESSAGE);
        }

        User user = token.getUser();
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        token.markResetTokenUsed();   // resetToken chỉ dùng một lần

        emailService.sendPasswordChangedEmail(user.getEmail(), user.getFullName());
    }

    // ============================================================
    // ĐỔI MẬT KHẨU (đã đăng nhập)
    // ============================================================
    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Mật khẩu hiện tại không đúng");
        }
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new BadRequestException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }

        user.changePassword(passwordEncoder.encode(request.newPassword()));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
