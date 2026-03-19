package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.entity.TokenThuHoi;
import com.example.ql_chi_tieu.repository.TokenThuHoiRepository;
import com.example.ql_chi_tieu.utils.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuTokenThuHoi {

    private final TokenThuHoiRepository tokenThuHoiRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public void thuHoiToken(String token) {
        if (token == null || token.isBlank() || !jwtTokenProvider.kiemTraToken(token)) {
            return;
        }

        String jti = jwtTokenProvider.layJti(token);
        if (jti == null || jti.isBlank() || tokenThuHoiRepository.existsByJti(jti)) {
            return;
        }

        TokenThuHoi tokenThuHoi = new TokenThuHoi();
        tokenThuHoi.setJti(jti);
        tokenThuHoi.setEmail(jwtTokenProvider.layEmail(token));
        tokenThuHoi.setThoiDiemHetHan(jwtTokenProvider.layThoiDiemHetHan(token));

        tokenThuHoiRepository.save(tokenThuHoi);
        log.info("Đã thu hồi token cho {}", tokenThuHoi.getEmail());
    }

    public boolean daThuHoi(String token) {
        if (token == null || token.isBlank()) {
            return true;
        }

        String jti = jwtTokenProvider.layJti(token);
        if (jti == null || jti.isBlank()) {
            return true;
        }

        return tokenThuHoiRepository.existsByJti(jti);
    }
}
