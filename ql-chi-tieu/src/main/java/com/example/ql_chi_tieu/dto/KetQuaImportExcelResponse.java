package com.example.ql_chi_tieu.dto;

import lombok.Data;

import java.util.List;

@Data
public class KetQuaImportExcelResponse {
    private boolean thanhCong;
    private int tongSoBanGhi;
    private int soBanGhiHopLe;
    private int soBanGhiLoi;
    private String thongBao;
    private List<String> danhSachLoi;
}
