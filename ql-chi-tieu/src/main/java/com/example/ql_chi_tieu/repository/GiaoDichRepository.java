package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.GiaoDich;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GiaoDichRepository extends MongoRepository<GiaoDich, String> {

    Page<GiaoDich> findByMaNguoiDungOrderByNgayGiaoDichDesc(String maNguoiDung, Pageable pageable);

    List<GiaoDich> findByMaNguoiDungAndLoaiAndNgayGiaoDichBetween(
            String maNguoiDung, LoaiGiaoDich loai, LocalDate tuNgay, LocalDate denNgay);

    List<GiaoDich> findByMaNguoiDungOrderByNgayGiaoDichDesc(String maNguoiDung);

    // Lấy giao dịch gần nhất
    List<GiaoDich> findTop10ByMaNguoiDungOrderByNgayTaoDesc(String maNguoiDung);

    // Đếm số giao dịch theo loại
    long countByMaNguoiDungAndLoai(String maNguoiDung, LoaiGiaoDich loai);

    // Kiểm tra danh mục có giao dịch không
    boolean existsByMaDanhMuc(String maDanhMuc);

    // Lấy giao dịch theo danh mục
    List<GiaoDich> findByMaDanhMuc(String maDanhMuc);
}
