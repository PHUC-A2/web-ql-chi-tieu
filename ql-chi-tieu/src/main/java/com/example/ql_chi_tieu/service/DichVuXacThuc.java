package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.*;
import com.example.ql_chi_tieu.entity.*;
import com.example.ql_chi_tieu.repository.MaOTPRepository;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import com.example.ql_chi_tieu.utils.HangSo;
import com.example.ql_chi_tieu.utils.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Dịch vụ xác thực: đăng ký, đăng nhập, xác thực OTP
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuXacThuc {

    private final NguoiDungRepository nguoiDungRepository;
    private final MaOTPRepository maOTPRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final DichVuEmail dichVuEmail;

    /**
     * Đăng ký tài khoản mới
     */
    public void dangKy(DangKyRequest request) {
        // Kiểm tra mật khẩu khớp
        if (!request.getMatKhau().equals(request.getXacNhanMatKhau())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        }

        // Kiểm tra email đã tồn tại
        if (nguoiDungRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng");
        }

        // Tạo tài khoản
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setEmail(request.getEmail().toLowerCase().trim());
        nguoiDung.setMatKhau(passwordEncoder.encode(request.getMatKhau()));
        nguoiDung.setHoVaTen(request.getHoVaTen() != null ? request.getHoVaTen() : "");
        nguoiDung.setAnhDaiDien(HangSo.AVATAR_MAC_DINH +
                java.net.URLEncoder.encode(nguoiDung.getHoVaTen().isEmpty() ? "User" : nguoiDung.getHoVaTen(),
                        java.nio.charset.StandardCharsets.UTF_8));
        nguoiDung.setVaiTro(VaiTro.NGUOI_DUNG);
        nguoiDung.setTrangThai(TrangThai.CHUA_XAC_THUC);
        nguoiDungRepository.save(nguoiDung);

        // Gửi OTP
        guiOTPXacThuc(nguoiDung.getEmail());

        log.info("Đăng ký thành công: {}", nguoiDung.getEmail());
    }

    /**
     * Gửi/gửi lại OTP xác thực email
     */
    public void guiOTPXacThuc(String email) {
        email = email.toLowerCase().trim();

        // Xóa OTP cũ nếu có
        maOTPRepository.deleteByEmail(email);

        String maOTP = taoMaOTP();

        MaOTP otp = new MaOTP();
        otp.setEmail(email);
        otp.setMaOTP(maOTP);
        otp.setLoai(LoaiOTP.XAC_THUC_EMAIL);
        otp.setThoiDiemHetHan(LocalDateTime.now().plusMinutes(HangSo.THOI_GIAN_OTP_PHUT));
        maOTPRepository.save(otp);

        dichVuEmail.guiOTP(email, maOTP);
    }

    /**
     * Gửi OTP đặt lại mật khẩu
     */
    public void guiOTPDatLaiMatKhau(String email) {
        String emailChuanHoa = email.toLowerCase().trim();
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(emailChuanHoa)
                .orElseThrow(() -> new RuntimeException("Email chưa được đăng ký"));

        if (nguoiDung.getTrangThai() == TrangThai.BI_KHOA) {
            throw new RuntimeException("Tài khoản đang bị khóa, không thể đặt lại mật khẩu");
        }

        maOTPRepository.deleteByEmail(emailChuanHoa);

        String maOTP = taoMaOTP();
        MaOTP otp = new MaOTP();
        otp.setEmail(emailChuanHoa);
        otp.setMaOTP(maOTP);
        otp.setLoai(LoaiOTP.DAT_LAI_MAT_KHAU);
        otp.setThoiDiemHetHan(LocalDateTime.now().plusMinutes(HangSo.THOI_GIAN_OTP_PHUT));
        maOTPRepository.save(otp);

        dichVuEmail.guiOTP(emailChuanHoa, maOTP);
        log.info("Đã gửi OTP đặt lại mật khẩu cho {}", emailChuanHoa);
    }

    /**
     * Đặt lại mật khẩu bằng OTP
     */
    public void datLaiMatKhau(DatLaiMatKhauRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        if (!request.getMatKhauMoi().equals(request.getXacNhanMatKhauMoi())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        }

        MaOTP otp = maOTPRepository
                .findByEmailAndMaOTPAndLoai(email, request.getMaOTP(), LoaiOTP.DAT_LAI_MAT_KHAU)
                .orElseThrow(() -> new RuntimeException("Mã OTP không hợp lệ hoặc đã hết hạn"));

        if (otp.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            maOTPRepository.delete(otp);
            throw new RuntimeException("Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới.");
        }

        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        nguoiDung.setMatKhau(passwordEncoder.encode(request.getMatKhauMoi()));
        nguoiDungRepository.save(nguoiDung);
        maOTPRepository.delete(otp);

        log.info("Đặt lại mật khẩu thành công cho {}", email);
    }

    /**
     * Xác thực OTP và kích hoạt tài khoản
     */
    public DangNhapResponse xacThucOTP(XacThucOTPRequest request) {
        // Tìm OTP
        MaOTP otp = maOTPRepository
                .findByEmailAndMaOTPAndLoai(request.getEmail(), request.getMaOTP(), LoaiOTP.XAC_THUC_EMAIL)
                .orElseThrow(() -> new RuntimeException("Mã OTP không hợp lệ hoặc đã hết hạn"));

        // Kiểm tra hết hạn
        if (otp.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            maOTPRepository.delete(otp);
            throw new RuntimeException("Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới.");
        }

        // Kích hoạt tài khoản
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        nguoiDung.setTrangThai(TrangThai.HOAT_DONG);
        nguoiDungRepository.save(nguoiDung);

        // Xóa OTP đã dùng
        maOTPRepository.delete(otp);

        // Tạo JWT token - tự động đăng nhập
        String token = jwtTokenProvider.taoToken(nguoiDung.getEmail(), nguoiDung.getVaiTro());
        log.info("Xác thực OTP thành công: {}", nguoiDung.getEmail());

        return new DangNhapResponse(token, nguoiDung.getEmail(),
                nguoiDung.getHoVaTen(), nguoiDung.getAnhDaiDien(), nguoiDung.getVaiTro());
    }

    /**
     * Đăng nhập
     */
    public DangNhapResponse dangNhap(DangNhapRequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không đúng"));

        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(request.getMatKhau(), nguoiDung.getMatKhau())) {
            throw new RuntimeException("Email hoặc mật khẩu không đúng");
        }

        // Kiểm tra trạng thái tài khoản
        switch (nguoiDung.getTrangThai()) {
            case CHUA_XAC_THUC ->
                throw new RuntimeException("Tài khoản chưa được xác thực email. Kiểm tra hộp thư của bạn.");
            case BI_KHOA -> throw new RuntimeException("Tài khoản đã bị khóa. Liên hệ admin để được hỗ trợ.");
            default -> {
                /* HOAT_DONG - cho phép đăng nhập */ }
        }

        String token = jwtTokenProvider.taoToken(nguoiDung.getEmail(), nguoiDung.getVaiTro());
        log.info("Đăng nhập thành công: {}", nguoiDung.getEmail());

        return new DangNhapResponse(token, nguoiDung.getEmail(),
                nguoiDung.getHoVaTen(), nguoiDung.getAnhDaiDien(), nguoiDung.getVaiTro());
    }

    private String taoMaOTP() {
        return String.format("%06d", new Random().nextInt(1_000_000));
    }
}
