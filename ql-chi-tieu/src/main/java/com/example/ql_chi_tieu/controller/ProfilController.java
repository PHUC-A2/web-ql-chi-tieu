package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.CapNhatProfilRequest;
import com.example.ql_chi_tieu.dto.DoiMatKhauRequest;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import com.example.ql_chi_tieu.service.DichVuLuuTruTep;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Controller hồ sơ và cài đặt người dùng
 */
@Controller
@RequiredArgsConstructor
public class ProfilController {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;
    private final DichVuLuuTruTep dichVuLuuTruTep;

    @GetMapping("/profile")
    public String trangHoSo(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "profile");
        return "profile";
    }

    @PutMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> capNhat(@RequestBody CapNhatProfilRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            if (request.getHoVaTen() != null)
                nguoiDung.setHoVaTen(request.getHoVaTen());
            if (request.getSoDienThoai() != null)
                nguoiDung.setSoDienThoai(request.getSoDienThoai());
            if (request.getDonViTien() != null)
                nguoiDung.setDonViTien(request.getDonViTien());
            if (request.getChuDe() != null)
                nguoiDung.setChuDe(request.getChuDe());
            if (request.getNgonNgu() != null)
                nguoiDung.setNgonNgu(request.getNgonNgu());
            if (request.getMuiGio() != null)
                nguoiDung.setMuiGio(request.getMuiGio());

            NguoiDung updated = nguoiDungRepository.save(nguoiDung);
            return ResponseEntity.ok(Map.of(
                    "thongBao", "Cập nhật thành công",
                    "hoVaTen", updated.getHoVaTen() != null ? updated.getHoVaTen() : ""));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/api/profile/avatar")
    @ResponseBody
    public ResponseEntity<?> taiAnhDaiDien(@RequestParam("file") MultipartFile file) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            String duongDan = dichVuLuuTruTep.luuAnhDaiDien(file);
            nguoiDung.setAnhDaiDien(duongDan);
            nguoiDungRepository.save(nguoiDung);
            return ResponseEntity.ok(Map.of("thongBao", "Cập nhật ảnh đại diện thành công", "anhDaiDien", duongDan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PostMapping("/api/profile/doi-mat-khau")
    @ResponseBody
    public ResponseEntity<?> doiMatKhau(@Valid @RequestBody DoiMatKhauRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();

            if (!passwordEncoder.matches(request.getMatKhauHienTai(), nguoiDung.getMatKhau())) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Mật khẩu hiện tại không đúng"));
            }

            if (!request.getMatKhauMoi().equals(request.getXacNhanMatKhauMoi())) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Mật khẩu xác nhận không khớp"));
            }

            if (request.getMatKhauMoi().equals(request.getMatKhauHienTai())) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Mật khẩu mới phải khác mật khẩu hiện tại"));
            }

            nguoiDung.setMatKhau(passwordEncoder.encode(request.getMatKhauMoi()));
            nguoiDungRepository.save(nguoiDung);

            return ResponseEntity.ok(Map.of("thongBao", "Đổi mật khẩu thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }
}
