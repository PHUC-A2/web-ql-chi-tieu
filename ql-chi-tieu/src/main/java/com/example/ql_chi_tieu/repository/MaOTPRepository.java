package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.LoaiOTP;
import com.example.ql_chi_tieu.entity.MaOTP;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaOTPRepository extends MongoRepository<MaOTP, String> {

    Optional<MaOTP> findByEmailAndMaOTPAndLoai(String email, String maOTP, LoaiOTP loai);

    Optional<MaOTP> findByEmailAndLoai(String email, LoaiOTP loai);

    void deleteByEmail(String email);
}
