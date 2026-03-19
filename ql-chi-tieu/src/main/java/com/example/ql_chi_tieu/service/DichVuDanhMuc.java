package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.DanhMucRequest;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import com.example.ql_chi_tieu.repository.DanhMucRepository;
import com.example.ql_chi_tieu.repository.GiaoDichRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dịch vụ quản lý danh mục thu chi
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuDanhMuc {

    private final DanhMucRepository danhMucRepository;
    private final GiaoDichRepository giaoDichRepository;
    private final MongoTemplate mongoTemplate;

    /**
     * Lấy danh mục theo loại giao dịch (hệ thống + của user)
     */
    public List<DanhMuc> layDanhMucTheoLoai(String maNguoiDung, LoaiGiaoDich loai) {
        // Lấy danh mục hệ thống + danh mục cá nhân của user
        Query query = new Query(
                new Criteria().orOperator(
                        Criteria.where("laDanhMucHeThong").is(true).and("loai").is(loai.name()),
                        Criteria.where("maNguoiDung").is(maNguoiDung).and("loai").is(loai.name())
                )
        );
        return mongoTemplate.find(query, DanhMuc.class);
    }

    /**
     * Lấy tất cả danh mục của user (hệ thống + cá nhân)
     */
    public List<DanhMuc> layTatCaDanhMuc(String maNguoiDung) {
        Query query = new Query(
                new Criteria().orOperator(
                        Criteria.where("laDanhMucHeThong").is(true),
                        Criteria.where("maNguoiDung").is(maNguoiDung)
                )
        );
        return mongoTemplate.find(query, DanhMuc.class);
    }

    /**
     * Tạo danh mục cá nhân mới
     */
    public DanhMuc them(String maNguoiDung, DanhMucRequest request) {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setMaNguoiDung(maNguoiDung);
        danhMuc.setTen(request.getTen());
        danhMuc.setLoai(request.getLoai());
        danhMuc.setBieuTuong(request.getBieuTuong());
        danhMuc.setMaMau(request.getMaMau());
        danhMuc.setLaDanhMucHeThong(false);
        return danhMucRepository.save(danhMuc);
    }

    /**
     * Cập nhật danh mục cá nhân
     */
    public DanhMuc capNhat(String maNguoiDung, String id, DanhMucRequest request) {
        DanhMuc danhMuc = danhMucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        if (Boolean.TRUE.equals(danhMuc.getLaDanhMucHeThong())) {
            throw new RuntimeException("Không thể sửa danh mục hệ thống");
        }
        if (!maNguoiDung.equals(danhMuc.getMaNguoiDung())) {
            throw new RuntimeException("Không có quyền sửa danh mục này");
        }

        danhMuc.setTen(request.getTen());
        danhMuc.setBieuTuong(request.getBieuTuong());
        danhMuc.setMaMau(request.getMaMau());
        return danhMucRepository.save(danhMuc);
    }

    /**
     * Xóa danh mục cá nhân (chỉ khi chưa có giao dịch)
     */
    public void xoa(String maNguoiDung, String id) {
        DanhMuc danhMuc = danhMucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        if (Boolean.TRUE.equals(danhMuc.getLaDanhMucHeThong())) {
            throw new RuntimeException("Không thể xóa danh mục hệ thống");
        }
        if (!maNguoiDung.equals(danhMuc.getMaNguoiDung())) {
            throw new RuntimeException("Không có quyền xóa danh mục này");
        }
        if (giaoDichRepository.existsByMaDanhMuc(id)) {
            throw new RuntimeException("Không thể xóa danh mục đã có giao dịch");
        }

        danhMucRepository.delete(danhMuc);
    }
}
