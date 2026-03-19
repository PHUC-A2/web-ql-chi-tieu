package com.example.ql_chi_tieu.utils;

import com.example.ql_chi_tieu.entity.NguoiDung;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Tiện ích lấy người dùng đang đăng nhập từ SecurityContext
 */
public class LayNguoiDungHienTai {

    /**
     * Lấy NguoiDung từ SecurityContextHolder
     * JwtAuthFilter đã đặt NguoiDung làm principal
     */
    public static NguoiDung lay() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Chưa đăng nhập");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof NguoiDung nguoiDung) {
            return nguoiDung;
        }
        throw new RuntimeException("Phiên đăng nhập không hợp lệ");
    }

    private LayNguoiDungHienTai() {}
}
