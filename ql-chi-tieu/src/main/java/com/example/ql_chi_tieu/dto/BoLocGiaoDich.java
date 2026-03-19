package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class BoLocGiaoDich {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tuNgay;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate denNgay;

    private String maDanhMuc;
    private LoaiGiaoDich loai;
    private Double soTienMin;
    private Double soTienMax;
    private String nhan;
}
