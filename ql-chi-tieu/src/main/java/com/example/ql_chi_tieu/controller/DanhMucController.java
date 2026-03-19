package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.DanhMucRequest;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuDanhMuc;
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
 * Controller quản lý danh mục
 */
@Controller
@RequiredArgsConstructor
public class DanhMucController {

    private final DichVuDanhMuc dichVuDanhMuc;

    @GetMapping("/danh-muc")
    public String trangDanhMuc(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        List<DanhMuc> danhMucs = dichVuDanhMuc.layTatCaDanhMuc(nguoiDung.getId());
        model.addAttribute("danhMucs", danhMucs);
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "danh-muc");
        return "danh-muc";
    }

    @GetMapping("/api/danh-muc")
    @ResponseBody
    public ResponseEntity<List<DanhMuc>> layDanhSach(
            @RequestParam(required = false) LoaiGiaoDich loai) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        List<DanhMuc> result = loai != null
                ? dichVuDanhMuc.layDanhMucTheoLoai(nguoiDung.getId(), loai)
                : dichVuDanhMuc.layTatCaDanhMuc(nguoiDung.getId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/danh-muc")
    @ResponseBody
    public ResponseEntity<?> them(@Valid @RequestBody DanhMucRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            DanhMuc result = dichVuDanhMuc.them(nguoiDung.getId(), request);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PutMapping("/api/danh-muc/{id}")
    @ResponseBody
    public ResponseEntity<?> capNhat(@PathVariable String id,
                                      @Valid @RequestBody DanhMucRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            DanhMuc result = dichVuDanhMuc.capNhat(nguoiDung.getId(), id, request);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @DeleteMapping("/api/danh-muc/{id}")
    @ResponseBody
    public ResponseEntity<?> xoa(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            dichVuDanhMuc.xoa(nguoiDung.getId(), id);
            return ResponseEntity.ok(Map.of("thongBao", "Xóa danh mục thành công"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }
}
