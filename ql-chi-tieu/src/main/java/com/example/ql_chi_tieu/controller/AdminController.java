package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.NguoiDungAdminResponse;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuAdmin;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final DichVuAdmin dichVuAdmin;

    @GetMapping("/admin")
    public String trangAdmin(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "admin");
        model.addAttribute("thongKe", dichVuAdmin.layThongKeHeThong());
        return "admin";
    }

    @GetMapping("/api/admin/thong-ke")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> layThongKe() {
        return ResponseEntity.ok(dichVuAdmin.layThongKeHeThong());
    }

    @GetMapping("/api/admin/nguoi-dung")
    @ResponseBody
    public ResponseEntity<Page<NguoiDungAdminResponse>> layNguoiDung(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(dichVuAdmin.layDanhSachNguoiDung(tuKhoa, page, size));
    }

    @PostMapping("/api/admin/nguoi-dung/{id}/khoa")
    @ResponseBody
    public ResponseEntity<?> khoa(@PathVariable String id) {
        dichVuAdmin.khoaTaiKhoan(id);
        return ResponseEntity.ok(Map.of("thongBao", "Đã khóa tài khoản"));
    }

    @PostMapping("/api/admin/nguoi-dung/{id}/mo-khoa")
    @ResponseBody
    public ResponseEntity<?> moKhoa(@PathVariable String id) {
        dichVuAdmin.moKhoaTaiKhoan(id);
        return ResponseEntity.ok(Map.of("thongBao", "Đã mở khóa tài khoản"));
    }
}
