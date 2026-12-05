package com.phuchai.badmintonbooking.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.UnsupportedEncodingException;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final String SENDER_NAME = "Badminton Booking";

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    @Async("mailTaskExecutor")
    @Override
    public void sendOtpEmail(String to, String fullName, String otp, int expirationMinutes) {
        String html = """
                <div style="font-family:Arial,sans-serif;max-width:480px;margin:auto;padding:24px;
                            border:1px solid #e5e7eb;border-radius:8px">
                  <h2 style="color:#16a34a;margin-top:0">Badminton Booking</h2>
                  <p>Xin chào <b>%s</b>,</p>
                  <p>Mã xác thực đặt lại mật khẩu của bạn là:</p>
                  <p style="font-size:32px;font-weight:bold;letter-spacing:8px;text-align:center;
                            background:#f3f4f6;padding:16px;border-radius:8px">%s</p>
                  <p>Mã có hiệu lực trong <b>%d phút</b>. Không chia sẻ mã này với bất kỳ ai.</p>
                  <p style="color:#6b7280;font-size:13px">Nếu bạn không yêu cầu, hãy bỏ qua email này.</p>
                </div>
                """.formatted(HtmlUtils.htmlEscape(fullName), otp, expirationMinutes);

        sendQuietly(to, "Mã xác thực đặt lại mật khẩu", html);
    }

    @Async("mailTaskExecutor")
    @Override
    public void sendPasswordChangedEmail(String to, String fullName) {
        String html = """
                <div style="font-family:Arial,sans-serif;max-width:480px;margin:auto;padding:24px;
                            border:1px solid #e5e7eb;border-radius:8px">
                  <h2 style="color:#16a34a;margin-top:0">Badminton Booking</h2>
                  <p>Xin chào <b>%s</b>,</p>
                  <p>Mật khẩu tài khoản của bạn vừa được thay đổi thành công.</p>
                  <p style="color:#6b7280;font-size:13px">Nếu không phải bạn thực hiện, hãy liên hệ hỗ trợ ngay.</p>
                </div>
                """.formatted(HtmlUtils.htmlEscape(fullName));

        sendQuietly(to, "Mật khẩu của bạn đã được thay đổi", html);
    }

    @Override
    public void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from, SENDER_NAME);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Đã gửi mail '{}' tới {}", subject, to);
        } catch (MailException e) {
            log.error("Gửi mail tới {} thất bại", to, e);
            throw e;
        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Tạo mail gửi tới {} thất bại", to, e);
            throw new IllegalStateException("Không thể tạo email", e);
        }
    }

    /**
     * Dùng cho mail chạy nền: lỗi đã được ghi log trong sendHtml, không ném tiếp.
     */
    private void sendQuietly(String to, String subject, String html) {
        try {
            sendHtml(to, subject, html);
        } catch (RuntimeException ignored) {
            // đã log ở sendHtml
        }
    }
}
