package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.BoLocGiaoDich;
import com.example.ql_chi_tieu.dto.GiaoDichRequest;
import com.example.ql_chi_tieu.dto.GiaoDichResponse;
import com.example.ql_chi_tieu.dto.KetQuaImportExcelResponse;
import com.example.ql_chi_tieu.dto.ThongKeNhanResponse;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuDanhMuc;
import com.example.ql_chi_tieu.service.DichVuGiaoDich;
import com.example.ql_chi_tieu.service.DichVuXuatDuLieu;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Controller quản lý giao dịch (chi tiêu + thu nhập)
 */
@Controller
@RequiredArgsConstructor
public class GiaoDichController {

    private final DichVuGiaoDich dichVuGiaoDich;
    private final DichVuDanhMuc dichVuDanhMuc;
    private final DichVuXuatDuLieu dichVuXuatDuLieu;

    // ────────── Trang Chi Tiêu ──────────

    @GetMapping("/chi-tieu")
    public String trangChiTieu(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        List<DanhMuc> danhMucs = dichVuDanhMuc.layDanhMucTheoLoai(nguoiDung.getId(), LoaiGiaoDich.CHI_TIEU);
        model.addAttribute("danhMucs", danhMucs);
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "chi-tieu");
        return "chi-tieu";
    }

    // ────────── Trang Thu Nhập ──────────

    @GetMapping("/thu-nhap")
    public String trangThuNhap(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        List<DanhMuc> danhMucs = dichVuDanhMuc.layDanhMucTheoLoai(nguoiDung.getId(), LoaiGiaoDich.THU_NHAP);
        model.addAttribute("danhMucs", danhMucs);
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "thu-nhap");
        return "thu-nhap";
    }

    // ────────── API Giao Dịch ──────────

    @PostMapping("/api/giao-dich")
    @ResponseBody
    public ResponseEntity<?> them(@Valid @RequestBody GiaoDichRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            GiaoDichResponse response = dichVuGiaoDich.them(nguoiDung.getId(), request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @GetMapping("/api/giao-dich")
    @ResponseBody
    public ResponseEntity<Page<GiaoDichResponse>> layDanhSach(
            BoLocGiaoDich boLoc,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "ngayGiaoDich") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(required = false) Double tuSoTien,
            @RequestParam(required = false) Double denSoTien) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();

        if (boLoc == null) {
            boLoc = new BoLocGiaoDich();
        }
        if (boLoc.getSoTienMin() == null && tuSoTien != null) {
            boLoc.setSoTienMin(tuSoTien);
        }
        if (boLoc.getSoTienMax() == null && denSoTien != null) {
            boLoc.setSoTienMax(denSoTien);
        }

        String truongSapXep = chuanHoaTruongSapXep(sortBy);
        Sort.Direction huongSapXep = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(huongSapXep, truongSapXep).and(Sort.by(Sort.Direction.DESC, "ngayTao")));

        Page<GiaoDichResponse> result = dichVuGiaoDich.layDanhSach(
                nguoiDung.getId(), boLoc, pageRequest);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/giao-dich/{id}")
    @ResponseBody
    public ResponseEntity<?> layChiTiet(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            GiaoDichResponse response = dichVuGiaoDich.layChiTiet(nguoiDung.getId(), id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @PutMapping("/api/giao-dich/{id}")
    @ResponseBody
    public ResponseEntity<?> capNhat(@PathVariable String id,
            @Valid @RequestBody GiaoDichRequest request) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            GiaoDichResponse response = dichVuGiaoDich.capNhat(nguoiDung.getId(), id, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @DeleteMapping("/api/giao-dich/{id}")
    @ResponseBody
    public ResponseEntity<?> xoa(@PathVariable String id) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            dichVuGiaoDich.xoa(nguoiDung.getId(), id);
            return ResponseEntity.ok(Map.of("thongBao", "Xóa giao dịch thành công"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @GetMapping("/api/giao-dich/tags-goi-y")
    @ResponseBody
    public ResponseEntity<List<String>> layGoiYNhan(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) Integer gioiHan,
            @RequestParam(required = false) LoaiGiaoDich loai) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        return ResponseEntity.ok(dichVuGiaoDich.layGoiYNhan(nguoiDung.getId(), tuKhoa, gioiHan, loai));
    }

    @GetMapping("/api/giao-dich/tags-thong-ke")
    @ResponseBody
    public ResponseEntity<List<ThongKeNhanResponse>> layThongKeNhan(
            @RequestParam(required = false) Integer gioiHan,
            @RequestParam(required = false) LoaiGiaoDich loai) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        return ResponseEntity.ok(dichVuGiaoDich.layThongKeNhan(nguoiDung.getId(), gioiHan, loai));
    }

    @GetMapping("/api/giao-dich/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> xuatExcel(BoLocGiaoDich boLoc) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        byte[] data = dichVuXuatDuLieu.xuatExcel(nguoiDung.getId(), boLoc);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=giao-dich.xlsx")
                .contentType(
                        MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @GetMapping("/api/giao-dich/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> xuatPdf(BoLocGiaoDich boLoc) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        byte[] data = dichVuXuatDuLieu.xuatPdf(nguoiDung.getId(), boLoc);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=giao-dich.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }

    @PostMapping(value = "/api/giao-dich/import/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<?> nhapExcel(
            @RequestParam("tep") MultipartFile tep,
            @RequestParam(required = false) LoaiGiaoDich loaiMacDinh) {
        try {
            NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
            KetQuaImportExcelResponse ketQua = dichVuXuatDuLieu.nhapExcel(nguoiDung.getId(), tep, loaiMacDinh);
            return ResponseEntity.ok(ketQua);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }

    @GetMapping("/api/giao-dich/import/template")
    @ResponseBody
    public ResponseEntity<byte[]> taiMauImportExcel(@RequestParam(required = false) LoaiGiaoDich loaiMacDinh) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        byte[] data = dichVuXuatDuLieu.xuatMauNhapExcel(nguoiDung.getId(), loaiMacDinh);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=mau-import-giao-dich.xlsx")
                .contentType(
                        MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    private String chuanHoaTruongSapXep(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "ngayGiaoDich";
        }

        return switch (sortBy) {
            case "soTien", "maDanhMuc", "ngayGiaoDich", "ngayTao" -> sortBy;
            default -> "ngayGiaoDich";
        };
    }
}
