package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.MucTieu;
import com.example.ql_chi_tieu.entity.TrangThaiMucTieu;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MucTieuRepository extends MongoRepository<MucTieu, String> {

    List<MucTieu> findByMaNguoiDungOrderByNgayTaoDesc(String maNguoiDung);

    List<MucTieu> findByMaNguoiDungAndTrangThai(String maNguoiDung, TrangThaiMucTieu trangThai);

    Optional<MucTieu> findByIdAndMaNguoiDung(String id, String maNguoiDung);
}
