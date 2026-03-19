package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.BoLocGiaoDich;
import com.example.ql_chi_tieu.dto.GiaoDichRequest;
import com.example.ql_chi_tieu.dto.GiaoDichResponse;
import com.example.ql_chi_tieu.dto.ThongKeNhanResponse;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.GiaoDich;
import com.example.ql_chi_tieu.repository.DanhMucRepository;
import com.example.ql_chi_tieu.repository.GiaoDichRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dịch vụ quản lý giao dịch thu chi
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuGiaoDich {

    private final GiaoDichRepository giaoDichRepository;
    private final DanhMucRepository danhMucRepository;
    private final MongoTemplate mongoTemplate;

    /**
     * Thêm giao dịch mới
     */
    public GiaoDichResponse them(String maNguoiDung, GiaoDichRequest request) {
        // Validate danh mục tồn tại
        DanhMuc danhMuc = danhMucRepository.findById(request.getMaDanhMuc())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        // Tạo giao dịch
        GiaoDich giaoDich = new GiaoDich();
        giaoDich.setMaNguoiDung(maNguoiDung);
        giaoDich.setMaDanhMuc(request.getMaDanhMuc());
        giaoDich.setSoTien(request.getSoTien());
        giaoDich.setMoTa(request.getMoTa());
        giaoDich.setNgayGiaoDich(request.getNgayGiaoDich());
        giaoDich.setLoai(request.getLoai());
        giaoDich.setNhan(request.getNhan() != null ? request.getNhan() : List.of());

        GiaoDich saved = giaoDichRepository.save(giaoDich);
        log.info("Thêm giao dịch {} - {} VND cho user {}", request.getLoai(), request.getSoTien(), maNguoiDung);
        return chuyenDoiSangResponse(saved, danhMuc);
    }

    /**
     * Lấy danh sách giao dịch có lọc và phân trang
     */
    public Page<GiaoDichResponse> layDanhSach(String maNguoiDung, BoLocGiaoDich boLoc, Pageable pageable) {
        Query query = xayDungQuery(maNguoiDung, boLoc);

        long tongSo = mongoTemplate.count(query, GiaoDich.class);

        query.with(pageable);
        List<GiaoDich> giaoDichs = mongoTemplate.find(query, GiaoDich.class);

        // Load tất cả danh mục cần thiết trong một lần truy vấn
        List<String> maDanhMucs = giaoDichs.stream()
                .map(GiaoDich::getMaDanhMuc).distinct().collect(Collectors.toList());
        Map<String, DanhMuc> danhMucMap = danhMucRepository.findAllById(maDanhMucs)
                .stream().collect(Collectors.toMap(DanhMuc::getId, d -> d));

        List<GiaoDichResponse> responses = giaoDichs.stream()
                .map(gd -> chuyenDoiSangResponse(gd, danhMucMap.get(gd.getMaDanhMuc())))
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, tongSo);
    }

    /**
     * Lấy chi tiết một giao dịch
     */
    public GiaoDichResponse layChiTiet(String maNguoiDung, String id) {
        GiaoDich giaoDich = giaoDichRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch"));

        if (!giaoDich.getMaNguoiDung().equals(maNguoiDung)) {
            throw new RuntimeException("Không có quyền xem giao dịch này");
        }

        DanhMuc danhMuc = danhMucRepository.findById(giaoDich.getMaDanhMuc()).orElse(null);
        return chuyenDoiSangResponse(giaoDich, danhMuc);
    }

    /**
     * Cập nhật giao dịch
     */
    public GiaoDichResponse capNhat(String maNguoiDung, String id, GiaoDichRequest request) {
        GiaoDich giaoDich = giaoDichRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch"));

        if (!giaoDich.getMaNguoiDung().equals(maNguoiDung)) {
            throw new RuntimeException("Không có quyền sửa giao dịch này");
        }

        DanhMuc danhMuc = danhMucRepository.findById(request.getMaDanhMuc())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        giaoDich.setMaDanhMuc(request.getMaDanhMuc());
        giaoDich.setSoTien(request.getSoTien());
        giaoDich.setMoTa(request.getMoTa());
        giaoDich.setNgayGiaoDich(request.getNgayGiaoDich());
        giaoDich.setLoai(request.getLoai());
        giaoDich.setNhan(request.getNhan() != null ? request.getNhan() : List.of());

        GiaoDich updated = giaoDichRepository.save(giaoDich);
        return chuyenDoiSangResponse(updated, danhMuc);
    }

    /**
     * Xóa giao dịch
     */
    public void xoa(String maNguoiDung, String id) {
        GiaoDich giaoDich = giaoDichRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch"));

        if (!giaoDich.getMaNguoiDung().equals(maNguoiDung)) {
            throw new RuntimeException("Không có quyền xóa giao dịch này");
        }

        giaoDichRepository.delete(giaoDich);
        log.info("Xóa giao dịch {} của user {}", id, maNguoiDung);
    }

    // ────────── Helpers ──────────

    private Query xayDungQuery(String maNguoiDung, BoLocGiaoDich boLoc) {
        Criteria criteria = Criteria.where("maNguoiDung").is(maNguoiDung);

        if (boLoc != null) {
            if (boLoc.getTuNgay() != null) {
                criteria = criteria.and("ngayGiaoDich").gte(boLoc.getTuNgay());
            }
            if (boLoc.getDenNgay() != null) {
                if (boLoc.getTuNgay() != null) {
                    // Đã có tuNgay criteria, cần dùng Criteria riêng
                    criteria = Criteria.where("maNguoiDung").is(maNguoiDung)
                            .and("ngayGiaoDich").gte(boLoc.getTuNgay()).lte(boLoc.getDenNgay());
                } else {
                    criteria = criteria.and("ngayGiaoDich").lte(boLoc.getDenNgay());
                }
            }
            if (boLoc.getMaDanhMuc() != null && !boLoc.getMaDanhMuc().isBlank()) {
                criteria = criteria.and("maDanhMuc").is(boLoc.getMaDanhMuc());
            }
            if (boLoc.getLoai() != null) {
                criteria = criteria.and("loai").is(boLoc.getLoai());
            }
            if (boLoc.getSoTienMin() != null) {
                criteria = criteria.and("soTien").gte(boLoc.getSoTienMin());
            }
            if (boLoc.getSoTienMax() != null) {
                criteria = criteria.and("soTien").lte(boLoc.getSoTienMax());
            }
            if (boLoc.getNhan() != null && !boLoc.getNhan().isBlank()) {
                List<String> danhSachNhan = tachDanhSachNhan(boLoc.getNhan());
                if (!danhSachNhan.isEmpty()) {
                    criteria = criteria.and("nhan").in(danhSachNhan);
                }
            }
        }

        return new Query(criteria);
    }

    public List<String> layGoiYNhan(String maNguoiDung, String tuKhoa, Integer gioiHan,
            com.example.ql_chi_tieu.entity.LoaiGiaoDich loai) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(taoCriteriaNhan(maNguoiDung, tuKhoa, loai)),
                Aggregation.unwind("nhan"),
                Aggregation.group("nhan").count().as("soLan"),
                Aggregation.sort(org.springframework.data.domain.Sort
                        .by(org.springframework.data.domain.Sort.Direction.DESC, "soLan")),
                Aggregation.limit(gioiHan != null ? gioiHan : 20));

        AggregationResults<Document> ketQua = mongoTemplate.aggregate(aggregation, "giao_dich", Document.class);
        return ketQua.getMappedResults().stream()
                .map(doc -> doc.getString("_id"))
                .filter(nhan -> nhan != null && !nhan.isBlank())
                .collect(Collectors.toList());
    }

    public List<ThongKeNhanResponse> layThongKeNhan(String maNguoiDung, Integer gioiHan,
            com.example.ql_chi_tieu.entity.LoaiGiaoDich loai) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(taoCriteriaNhan(maNguoiDung, null, loai)),
                Aggregation.unwind("nhan"),
                Aggregation.group("nhan").count().as("soLan"),
                Aggregation.sort(org.springframework.data.domain.Sort
                        .by(org.springframework.data.domain.Sort.Direction.DESC, "soLan")),
                Aggregation.limit(gioiHan != null ? gioiHan : 20));

        AggregationResults<Document> ketQua = mongoTemplate.aggregate(aggregation, "giao_dich", Document.class);
        return ketQua.getMappedResults().stream()
                .map(doc -> new ThongKeNhanResponse(doc.getString("_id"), ((Number) doc.get("soLan")).longValue()))
                .collect(Collectors.toList());
    }

    private Criteria taoCriteriaNhan(String maNguoiDung, String tuKhoa,
            com.example.ql_chi_tieu.entity.LoaiGiaoDich loai) {
        List<Criteria> danhSach = new ArrayList<>();
        danhSach.add(Criteria.where("maNguoiDung").is(maNguoiDung));
        danhSach.add(Criteria.where("nhan").exists(true).ne(List.of()));

        if (loai != null) {
            danhSach.add(Criteria.where("loai").is(loai));
        }

        if (tuKhoa != null && !tuKhoa.isBlank()) {
            danhSach.add(Criteria.where("nhan").regex(tuKhoa, "i"));
        }

        return new Criteria().andOperator(danhSach.toArray(new Criteria[0]));
    }

    private List<String> tachDanhSachNhan(String nhanText) {
        if (nhanText == null || nhanText.isBlank()) {
            return List.of();
        }

        return java.util.Arrays.stream(nhanText.split(","))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .distinct()
                .collect(Collectors.toList());
    }

    GiaoDichResponse chuyenDoiSangResponse(GiaoDich giaoDich, DanhMuc danhMuc) {
        GiaoDichResponse response = new GiaoDichResponse();
        response.setId(giaoDich.getId());
        response.setMaDanhMuc(giaoDich.getMaDanhMuc());
        response.setSoTien(giaoDich.getSoTien());
        response.setMoTa(giaoDich.getMoTa());
        response.setNgayGiaoDich(giaoDich.getNgayGiaoDich());
        response.setLoai(giaoDich.getLoai());
        response.setNhan(giaoDich.getNhan());

        if (danhMuc != null) {
            response.setTenDanhMuc(danhMuc.getTen());
            response.setBieuTuongDanhMuc(danhMuc.getBieuTuong());
            response.setMaMauDanhMuc(danhMuc.getMaMau());
        } else {
            response.setTenDanhMuc("Khác");
            response.setBieuTuongDanhMuc("📁");
            response.setMaMauDanhMuc("#6B7280");
        }

        return response;
    }
}
