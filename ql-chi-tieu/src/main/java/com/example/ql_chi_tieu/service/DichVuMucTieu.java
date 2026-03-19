package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.MucTieuRequest;
import com.example.ql_chi_tieu.entity.MucTieu;
import com.example.ql_chi_tieu.entity.TrangThaiMucTieu;
import com.example.ql_chi_tieu.repository.MucTieuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dịch vụ quản lý mục tiêu tiết kiệm
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuMucTieu {

    private final MucTieuRepository mucTieuRepository;

    public List<MucTieu> layDanhSach(String maNguoiDung) {
        return mucTieuRepository.findByMaNguoiDungOrderByNgayTaoDesc(maNguoiDung);
    }

    public MucTieu layChiTiet(String maNguoiDung, String id) {
        return mucTieuRepository.findByIdAndMaNguoiDung(id, maNguoiDung)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mục tiêu"));
    }

    public MucTieu them(String maNguoiDung, MucTieuRequest request) {
        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new RuntimeException("Ngày kết thúc phải sau ngày bắt đầu");
        }

        MucTieu mucTieu = new MucTieu();
        mucTieu.setMaNguoiDung(maNguoiDung);
        mucTieu.setTen(request.getTen());
        mucTieu.setMoTa(request.getMoTa());
        mucTieu.setSoTienMucTieu(request.getSoTienMucTieu());
        mucTieu.setSoTienHienTai(request.getSoTienHienTai() != null ? request.getSoTienHienTai() : 0.0);
        mucTieu.setNgayBatDau(request.getNgayBatDau());
        mucTieu.setNgayKetThuc(request.getNgayKetThuc());
        mucTieu.setBieuTuong(request.getBieuTuong());
        mucTieu.setMaMau(request.getMaMau());
        mucTieu.setTrangThai(TrangThaiMucTieu.DANG_THUC_HIEN);

        return mucTieuRepository.save(mucTieu);
    }

    public MucTieu capNhat(String maNguoiDung, String id, MucTieuRequest request) {
        MucTieu mucTieu = layChiTiet(maNguoiDung, id);

        mucTieu.setTen(request.getTen());
        mucTieu.setMoTa(request.getMoTa());
        mucTieu.setSoTienMucTieu(request.getSoTienMucTieu());
        if (request.getSoTienHienTai() != null) {
            mucTieu.setSoTienHienTai(request.getSoTienHienTai());
        }
        mucTieu.setNgayBatDau(request.getNgayBatDau());
        mucTieu.setNgayKetThuc(request.getNgayKetThuc());
        mucTieu.setBieuTuong(request.getBieuTuong());
        mucTieu.setMaMau(request.getMaMau());

        // Tự động đánh dấu hoàn thành nếu đã đạt mục tiêu
        if (mucTieu.getSoTienHienTai() >= mucTieu.getSoTienMucTieu()) {
            mucTieu.setTrangThai(TrangThaiMucTieu.HOAN_THANH);
        }

        return mucTieuRepository.save(mucTieu);
    }

    public void xoa(String maNguoiDung, String id) {
        MucTieu mucTieu = layChiTiet(maNguoiDung, id);
        mucTieuRepository.delete(mucTieu);
    }

    public MucTieu danhDauHoanThanh(String maNguoiDung, String id) {
        MucTieu mucTieu = layChiTiet(maNguoiDung, id);
        mucTieu.setTrangThai(TrangThaiMucTieu.HOAN_THANH);
        return mucTieuRepository.save(mucTieu);
    }

    public MucTieu capNhatSoTien(String maNguoiDung, String id, Double soTienMoi) {
        MucTieu mucTieu = layChiTiet(maNguoiDung, id);
        mucTieu.setSoTienHienTai(soTienMoi);
        if (soTienMoi >= mucTieu.getSoTienMucTieu()) {
            mucTieu.setTrangThai(TrangThaiMucTieu.HOAN_THANH);
        }
        return mucTieuRepository.save(mucTieu);
    }
}
