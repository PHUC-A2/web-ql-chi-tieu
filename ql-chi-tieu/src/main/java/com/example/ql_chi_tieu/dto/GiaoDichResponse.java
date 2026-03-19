package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class GiaoDichResponse {
    private String id;
    private String maDanhMuc;
    private Double soTien;
    private String tenDanhMuc;
    private String bieuTuongDanhMuc;
    private String maMauDanhMuc;
    private String moTa;
    private LocalDate ngayGiaoDich;
    private LoaiGiaoDich loai;
    private List<String> nhan;
}
