package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.entity.TrangThai;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NguoiDungRepository extends MongoRepository<NguoiDung, String> {

    Optional<NguoiDung> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByTrangThai(TrangThai trangThai);
}
