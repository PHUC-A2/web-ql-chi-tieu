package com.example.ql_chi_tieu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Dịch vụ gửi email - async để không block request
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuEmail {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    /**
     * Gửi mã OTP xác thực email
     */
    @Async
    public void guiOTP(String email, String maOTP) {
        if (mailUsername == null || mailUsername.isBlank()) {
            log.warn("Email chưa được cấu hình (MAIL_USERNAME trống) - bỏ qua gửi OTP tới {}", email);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailUsername);
            helper.setTo(email);
            helper.setSubject("🔐 Mã xác thực MoneyLux - " + maOTP);
            helper.setText(taoNoidungEmailOTP(maOTP), true);

            mailSender.send(message);
            log.info("Đã gửi OTP tới: {}", email);
        } catch (MessagingException e) {
            log.error("Lỗi gửi email OTP tới {}: {}", email, e.getMessage());
        }
    }

    private String taoNoidungEmailOTP(String maOTP) {
        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin:0;padding:0;background:#f8fafc;font-family:'Inter',Arial,sans-serif;">
                    <div style="max-width:480px;margin:40px auto;background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 4px 24px rgba(15,23,42,0.12);">
                        <!-- Header -->
                        <div style="background:linear-gradient(135deg,#1e293b,#0891b2);padding:32px;text-align:center;">
                            <h1 style="color:#d4af37;margin:0;font-size:28px;font-weight:700;">💰 MoneyLux</h1>
                            <p style="color:#cbd5e1;margin:8px 0 0;font-size:14px;">Hệ thống quản lý chi tiêu cá nhân</p>
                        </div>
                        <!-- Body -->
                        <div style="padding:40px 32px;">
                            <h2 style="color:#1e293b;margin:0 0 16px;font-size:22px;">Xác thực tài khoản</h2>
                            <p style="color:#475569;margin:0 0 24px;line-height:1.6;">
                                Cảm ơn bạn đã đăng ký MoneyLux! Sử dụng mã OTP dưới đây để kích hoạt tài khoản:
                            </p>
                            <!-- OTP Box -->
                            <div style="background:linear-gradient(135deg,#1e293b,#0f172a);border-radius:12px;padding:28px;text-align:center;margin:0 0 24px;">
                                <p style="color:#94a3b8;margin:0 0 12px;font-size:14px;text-transform:uppercase;letter-spacing:2px;">Mã xác thực</p>
                                <div style="font-size:48px;font-weight:700;color:#d4af37;letter-spacing:12px;font-family:monospace;">
                                    %s
                                </div>
                                <p style="color:#64748b;margin:16px 0 0;font-size:13px;">⏰ Có hiệu lực trong 10 phút</p>
                            </div>
                            <p style="color:#94a3b8;font-size:13px;margin:0;line-height:1.6;">
                                Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email này.
                                Mã OTP chỉ dùng một lần.
                            </p>
                        </div>
                        <!-- Footer -->
                        <div style="background:#f8fafc;padding:20px 32px;border-top:1px solid #e2e8f0;text-align:center;">
                            <p style="color:#94a3b8;font-size:12px;margin:0;">© 2024 MoneyLux. Hệ thống quản lý tài chính cá nhân.</p>
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(maOTP);
    }
}
