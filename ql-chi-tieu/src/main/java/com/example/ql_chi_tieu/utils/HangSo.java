package com.example.ql_chi_tieu.utils;

/**
 * Các hằng số dùng chung trong ứng dụng
 */
public class HangSo {

    // Cookie / Header
    public static final String JWT_COOKIE_NAME = "jwt_token";
    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    // Phân trang
    public static final int SO_MUC_TREN_TRANG = 12;

    // OTP
    public static final int THOI_GIAN_OTP_PHUT = 10;

    // Avatar mặc định
    public static final String AVATAR_MAC_DINH = "https://ui-avatars.com/api/?background=1e293b&color=d4af37&size=128&name=";

    private HangSo() {
        // Ngăn tạo instance
    }
}
