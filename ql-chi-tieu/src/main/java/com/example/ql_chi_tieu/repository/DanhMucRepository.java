package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanhMucRepository extends MongoRepository<DanhMuc, String> {

    // Lấy danh mục hệ thống theo loại
    List<DanhMuc> findByLaDanhMucHeThongTrueAndLoai(LoaiGiaoDich loai);

    // Lấy danh mục cá nhân theo loại
    List<DanhMuc> findByMaNguoiDungAndLoai(String maNguoiDung, LoaiGiaoDich loai);

    // Lấy tất cả danh mục (hệ thống + cá nhân) theo loại
    List<DanhMuc> findByLoaiAndMaNguoiDungIsNull(LoaiGiaoDich loai);

    // Lấy danh mục của user (bao gồm hệ thống)
    List<DanhMuc> findByMaNguoiDungOrLaDanhMucHeThongTrue(String maNguoiDung);

    // Lấy theo loại (hệ thống + của user)
    List<DanhMuc> findByLoaiAndLaDanhMucHeThongTrueOrLoaiAndMaNguoiDung(
            LoaiGiaoDich loai1, LoaiGiaoDich loai2, String maNguoiDung);

    // Kiểm tra đã có danh mục hệ thống chưa
    boolean existsByLaDanhMucHeThongTrue();

    // Lấy danh mục cá nhân của user
    List<DanhMuc> findByMaNguoiDung(String maNguoiDung);
}
