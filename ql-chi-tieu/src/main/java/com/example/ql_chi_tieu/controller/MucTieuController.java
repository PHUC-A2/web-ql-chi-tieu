package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.MucTieuRequest;
import com.example.ql_chi_tieu.entity.MucTieu;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuMucTieu;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller quản lý mục tiêu tiết kiệm
 */
@Controller
@RequiredArgsConstructor
public class MucTieuController {

    private final DichVuMucTieu dichVuMucTieu;

    @GetMapping("/muc-tieu")
    public String trangMucTieu(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        List<MucTieu> mucTieus = dichVuMucTieu.layDanhSach(nguoiDung.getId());
        model.addAttribute("mucTieus", mucTieus);
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "muc-tieu");
        return "muc-tieu";
    }

    @PostMapping("/api/muc-tieu")
    @ResponseBody
    public ResponseEntity<?> them(@Valid @RequestBody MucTieuRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            MucTieu result = dichVuMucTieu.them(nguoiDung.getId(), request);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @GetMapping("/api/muc-tieu")
    @ResponseBody
    public ResponseEntity<List<MucTieu>> layDanhSach() {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        return ResponseEntity.ok(dichVuMucTieu.layDanhSach(nguoiDung.getId()));
    }

    @GetMapping("/api/muc-tieu/{id}")
    @ResponseBody
    public ResponseEntity<?> layChiTiet(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            return ResponseEntity.ok(dichVuMucTieu.layChiTiet(nguoiDung.getId(), id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PutMapping("/api/muc-tieu/{id}")
    @ResponseBody
    public ResponseEntity<?> capNhat(@PathVariable String id,
                                      @Valid @RequestBody MucTieuRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            MucTieu result = dichVuMucTieu.capNhat(nguoiDung.getId(), id, request);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PatchMapping("/api/muc-tieu/{id}/so-tien")
    @ResponseBody
    public ResponseEntity<?> capNhatSoTien(@PathVariable String id,
                                            @RequestBody Map<String, Double> body) {
        try {
            Double soTienMoi = body.get("soTienHienTai");
            if (soTienMoi == null) {
                return ResponseEntity.badRequest().body(Map.of("loi", "Số tiền không được để trống"));
            }
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            MucTieu result = dichVuMucTieu.capNhatSoTien(nguoiDung.getId(), id, soTienMoi);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PatchMapping("/api/muc-tieu/{id}/hoan-thanh")
    @ResponseBody
    public ResponseEntity<?> danhDauHoanThanh(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            return ResponseEntity.ok(dichVuMucTieu.danhDauHoanThanh(nguoiDung.getId(), id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @DeleteMapping("/api/muc-tieu/{id}")
    @ResponseBody
    public ResponseEntity<?> xoa(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            dichVuMucTieu.xoa(nguoiDung.getId(), id);
            return ResponseEntity.ok(Map.of("thongBao", "Xóa mục tiêu thành công"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }
}
