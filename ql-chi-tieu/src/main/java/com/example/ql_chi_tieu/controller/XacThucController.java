package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.DangKyRequest;
import com.example.ql_chi_tieu.dto.DangNhapRequest;
import com.example.ql_chi_tieu.dto.DangNhapResponse;
import com.example.ql_chi_tieu.dto.DatLaiMatKhauRequest;
import com.example.ql_chi_tieu.dto.QuenMatKhauRequest;
import com.example.ql_chi_tieu.dto.XacThucOTPRequest;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuTokenThuHoi;
import com.example.ql_chi_tieu.service.DichVuXacThuc;
import com.example.ql_chi_tieu.utils.HangSo;
import com.example.ql_chi_tieu.utils.JwtTokenProvider;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

/**
 * Controller xác thực: đăng ký, đăng nhập, OTP, đăng xuất
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class XacThucController {

    private final DichVuXacThuc dichVuXacThuc;
    private final JwtTokenProvider jwtTokenProvider;
    private final DichVuTokenThuHoi dichVuTokenThuHoi;

    // ────────── Trang HTML ──────────

    @GetMapping("/login")
    public ModelAndView trangDangNhap() {
        return new ModelAndView("auth/login");
    }

    @GetMapping("/register")
    public ModelAndView trangDangKy() {
        return new ModelAndView("auth/register");
    }

    @GetMapping("/verify")
    public ModelAndView trangXacThuc(@RequestParam(required = false) String email) {
        ModelAndView mav = new ModelAndView("auth/verify");
        mav.addObject("email", email != null ? email : "");
        return mav;
    }

    @GetMapping("/forgot-password")
    public ModelAndView trangQuenMatKhau() {
        return new ModelAndView("auth/forgot-password");
    }

    @GetMapping("/reset-password")
    public ModelAndView trangDatLaiMatKhau(@RequestParam(required = false) String email) {
        ModelAndView mav = new ModelAndView("auth/reset-password");
        mav.addObject("email", email != null ? email : "");
        return mav;
    }

    // ────────── API ──────────

    @PostMapping("/register")
    public ResponseEntity<?> dangKy(@Valid @RequestBody DangKyRequest request) {
        try {
            dichVuXacThuc.dangKy(request);
            return ResponseEntity.ok(Map.of(
                    "thanhCong", true,
                    "thongBao", "Đăng ký thành công! Kiểm tra email để lấy mã xác thực.",
                    "email", request.getEmail()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> xacThucOTP(@Valid @RequestBody XacThucOTPRequest request,
            HttpServletResponse response) {
        try {
            DangNhapResponse result = dichVuXacThuc.xacThucOTP(request);
            datCookieJWT(response, result.getToken());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> guiLaiOTP(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Email không được để trống"));
            }
            dichVuXacThuc.guiOTPXacThuc(email);
            return ResponseEntity.ok(Map.of("thongBao", "Đã gửi lại mã OTP. Kiểm tra email của bạn."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> quenMatKhau(@Valid @RequestBody QuenMatKhauRequest request) {
        try {
            dichVuXacThuc.guiOTPDatLaiMatKhau(request.getEmail());
            return ResponseEntity.ok(Map.of(
                    "thongBao", "Đã gửi mã OTP đặt lại mật khẩu. Vui lòng kiểm tra email.",
                    "email", request.getEmail().toLowerCase().trim()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/resend-reset-otp")
    public ResponseEntity<?> guiLaiOTPDatLai(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Email không được để trống"));
            }
            dichVuXacThuc.guiOTPDatLaiMatKhau(email);
            return ResponseEntity.ok(Map.of("thongBao", "Đã gửi lại mã OTP đặt lại mật khẩu."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> datLaiMatKhau(@Valid @RequestBody DatLaiMatKhauRequest request) {
        try {
            dichVuXacThuc.datLaiMatKhau(request);
            return ResponseEntity.ok(Map.of("thongBao", "Đặt lại mật khẩu thành công"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> dangNhap(@Valid @RequestBody DangNhapRequest request,
            HttpServletResponse response) {
        try {
            DangNhapResponse result = dichVuXacThuc.dangNhap(request);
            datCookieJWT(response, result.getToken());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(HttpServletResponse response) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            String tokenMoi = jwtTokenProvider.taoToken(nguoiDung.getEmail(), nguoiDung.getVaiTro());
            datCookieJWT(response, tokenMoi);
            return ResponseEntity.ok(Map.of("thanhCong", true));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("loi", "Phiên đăng nhập không hợp lệ"));
        }
    }

    @GetMapping("/logout")
    public void dangXuat(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String token = layTokenTuCookie(request);
        dichVuTokenThuHoi.thuHoiToken(token);

        Cookie cookie = new Cookie(HangSo.JWT_COOKIE_NAME, "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        response.sendRedirect("/");
    }

    // ────────── Helper ──────────

    private void datCookieJWT(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(HangSo.JWT_COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(jwtTokenProvider.layThoiLuongTokenGiay());
        response.addCookie(cookie);
    }

    private String layTokenTuCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (HangSo.JWT_COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
