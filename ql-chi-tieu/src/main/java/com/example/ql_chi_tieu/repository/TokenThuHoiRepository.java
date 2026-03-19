package com.example.ql_chi_tieu.repository;

import com.example.ql_chi_tieu.entity.TokenThuHoi;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenThuHoiRepository extends MongoRepository<TokenThuHoi, String> {

    boolean existsByJti(String jti);
}
