package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.VaiTro;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DangNhapResponse {
    private String token;
    private String email;
    private String hoVaTen;
    private String anhDaiDien;
    private VaiTro vaiTro;
}
