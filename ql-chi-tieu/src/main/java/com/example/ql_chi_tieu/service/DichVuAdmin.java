package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.NguoiDungAdminResponse;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.entity.TrangThai;
import com.example.ql_chi_tieu.repository.GiaoDichRepository;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DichVuAdmin {

    private final NguoiDungRepository nguoiDungRepository;
    private final GiaoDichRepository giaoDichRepository;
    private final MongoTemplate mongoTemplate;

    public Map<String, Object> layThongKeHeThong() {
        long tongNguoiDung = nguoiDungRepository.count();
        long tongHoatDong = nguoiDungRepository.countByTrangThai(TrangThai.HOAT_DONG);
        long tongBiKhoa = nguoiDungRepository.countByTrangThai(TrangThai.BI_KHOA);
        long tongGiaoDich = giaoDichRepository.count();

        return Map.of(
                "tongNguoiDung", tongNguoiDung,
                "tongHoatDong", tongHoatDong,
                "tongBiKhoa", tongBiKhoa,
                "tongGiaoDich", tongGiaoDich);
    }

    public Page<NguoiDungAdminResponse> layDanhSachNguoiDung(String tuKhoa, int page, int size) {
        Criteria criteria = new Criteria();
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            criteria = new Criteria().orOperator(
                    Criteria.where("email").regex(tuKhoa, "i"),
                    Criteria.where("hoVaTen").regex(tuKhoa, "i"));
        }

        Query query = new Query(criteria);
        long tong = mongoTemplate.count(query, NguoiDung.class);
        query.with(PageRequest.of(page, size));

        List<NguoiDungAdminResponse> danhSach = mongoTemplate.find(query, NguoiDung.class).stream()
                .map(this::chuyenDoi)
                .toList();

        return new PageImpl<>(danhSach, PageRequest.of(page, size), tong);
    }

    public void khoaTaiKhoan(String id) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        nguoiDung.setTrangThai(TrangThai.BI_KHOA);
        nguoiDungRepository.save(nguoiDung);
    }

    public void moKhoaTaiKhoan(String id) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        nguoiDung.setTrangThai(TrangThai.HOAT_DONG);
        nguoiDungRepository.save(nguoiDung);
    }

    private NguoiDungAdminResponse chuyenDoi(NguoiDung nguoiDung) {
        NguoiDungAdminResponse dto = new NguoiDungAdminResponse();
        dto.setId(nguoiDung.getId());
        dto.setEmail(nguoiDung.getEmail());
        dto.setHoVaTen(nguoiDung.getHoVaTen());
        dto.setVaiTro(nguoiDung.getVaiTro());
        dto.setTrangThai(nguoiDung.getTrangThai());
        dto.setNgayTao(nguoiDung.getNgayTao());
        return dto;
    }
}
