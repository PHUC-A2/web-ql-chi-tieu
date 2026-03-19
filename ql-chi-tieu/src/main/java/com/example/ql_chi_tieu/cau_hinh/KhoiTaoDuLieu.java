package com.example.ql_chi_tieu.cau_hinh;

import com.example.ql_chi_tieu.entity.*;
import com.example.ql_chi_tieu.repository.DanhMucRepository;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Khởi tạo dữ liệu mặc định khi ứng dụng khởi động lần đầu
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KhoiTaoDuLieu implements CommandLineRunner {

    private final NguoiDungRepository nguoiDungRepository;
    private final DanhMucRepository danhMucRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.hoTen}")
    private String adminHoTen;

    @Override
    public void run(String... args) {
        taoAdminMacDinh();
        taoDanhMucHeThong();
    }

    private void taoAdminMacDinh() {
        if (nguoiDungRepository.existsByEmail(adminEmail)) {
            return;
        }

        NguoiDung admin = new NguoiDung();
        admin.setEmail(adminEmail);
        admin.setMatKhau(passwordEncoder.encode(adminPassword));
        admin.setHoVaTen(adminHoTen);
        admin.setVaiTro(VaiTro.QUAN_TRI);
        admin.setTrangThai(TrangThai.HOAT_DONG);
        admin.setAnhDaiDien("https://ui-avatars.com/api/?name=Admin&background=d4af37&color=1e293b&size=128");
        nguoiDungRepository.save(admin);
        log.info("✅ Tạo tài khoản admin: {}", adminEmail);
    }

    private void taoDanhMucHeThong() {
        if (danhMucRepository.existsByLaDanhMucHeThongTrue()) {
            return;
        }

        // Danh mục Chi Tiêu
        List<Object[]> chiTieu = List.of(
                new Object[]{"Ăn uống",   "🍔", "#EF4444"},
                new Object[]{"Di chuyển", "🚗", "#F97316"},
                new Object[]{"Nhà ở",     "🏠", "#8B5CF6"},
                new Object[]{"Y tế",      "💊", "#EC4899"},
                new Object[]{"Giáo dục",  "🎓", "#3B82F6"},
                new Object[]{"Giải trí",  "🎮", "#6366F1"},
                new Object[]{"Hóa đơn",   "💡", "#F59E0B"},
                new Object[]{"Mua sắm",   "🛒", "#10B981"}
        );

        // Danh mục Thu Nhập
        List<Object[]> thuNhap = List.of(
                new Object[]{"Lương",     "💼", "#059669"},
                new Object[]{"Thưởng",    "💸", "#0891B2"},
                new Object[]{"Freelance", "🎯", "#7C3AED"},
                new Object[]{"Đầu tư",   "💹", "#D97706"}
        );

        chiTieu.forEach(dm -> taoDanhMuc((String) dm[0], (String) dm[1], (String) dm[2], LoaiGiaoDich.CHI_TIEU));
        thuNhap.forEach(dm -> taoDanhMuc((String) dm[0], (String) dm[1], (String) dm[2], LoaiGiaoDich.THU_NHAP));

        log.info("✅ Tạo {} danh mục hệ thống thành công", chiTieu.size() + thuNhap.size());
    }

    private void taoDanhMuc(String ten, String bieuTuong, String maMau, LoaiGiaoDich loai) {
        DanhMuc dm = new DanhMuc();
        dm.setTen(ten);
        dm.setBieuTuong(bieuTuong);
        dm.setMaMau(maMau);
        dm.setLoai(loai);
        dm.setLaDanhMucHeThong(true);
        dm.setMaNguoiDung(null);
        danhMucRepository.save(dm);
    }
}
