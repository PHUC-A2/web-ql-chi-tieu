package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.TongQuanResponse;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.service.DichVuDashboard;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller Dashboard - trang tổng quan
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DichVuDashboard dichVuDashboard;

    @GetMapping("/")
    public String trangChu() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof NguoiDung) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/dashboard")
    public String trangChuong(Model model) {
        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        TongQuanResponse tongQuan = dichVuDashboard.layTongQuanThangNay(nguoiDung.getId());
        model.addAttribute("tongQuan", tongQuan);
        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("trangHienTai", "dashboard");
        return "dashboard";
    }

    @GetMapping("/api/dashboard/tong-quan")
    @ResponseBody
    public ResponseEntity<TongQuanResponse> layTongQuan(
            @RequestParam(required = false) String kyBaoCao) {

        NguoiDung nguoiDung = LayNguoiDungHienTai.lay();
        LocalDate denNgay = LocalDate.now();
        LocalDate tuNgay;

        switch (kyBaoCao != null ? kyBaoCao : "THANG_NAY") {
            case "THANG_TRUOC" -> {
                LocalDate dauThangTruoc = LocalDate.now().withDayOfMonth(1).minusMonths(1);
                denNgay = dauThangTruoc.withDayOfMonth(dauThangTruoc.lengthOfMonth());
                tuNgay = dauThangTruoc;
            }
            case "3_THANG" -> tuNgay = LocalDate.now().minusMonths(3);
            case "NAM_NAY" -> tuNgay = LocalDate.now().withDayOfYear(1);
            default -> tuNgay = LocalDate.now().withDayOfMonth(1);
        }

        TongQuanResponse response = dichVuDashboard.layTongQuan(nguoiDung.getId(), tuNgay, denNgay);
        return ResponseEntity.ok(response);
    }
}
