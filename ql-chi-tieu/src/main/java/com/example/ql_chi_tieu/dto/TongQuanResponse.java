package com.example.ql_chi_tieu.dto;

import lombok.Data;

import java.util.List;

@Data
public class TongQuanResponse {
    private Double tongThu = 0.0;
    private Double tongChi = 0.0;
    private Double soDu = 0.0;
    private Integer tyLeTietKiem = 0;

    private SoSanh soSanhThangTruoc;

    private List<ThongKeTheoDanhMuc> topChiTieu;

    private List<DiemBieuDo> bieuDoThuChi;

    @Data
    public static class SoSanh {
        private Integer phanTramThu = 0;
        private Integer phanTramChi = 0;
    }

    @Data
    public static class ThongKeTheoDanhMuc {
        private String tenDanhMuc;
        private String bieuTuong;
        private String maMau;
        private Double tongTien;
        private Integer phanTram;
    }

    @Data
    public static class DiemBieuDo {
        private String nhan;
        private Double thu;
        private Double chi;
    }
}
