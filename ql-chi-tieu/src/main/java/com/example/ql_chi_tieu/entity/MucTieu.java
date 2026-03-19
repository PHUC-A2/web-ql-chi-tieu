package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "muc_tieu")
@Data
public class MucTieu {

    @Id
    private String id;

    private String maNguoiDung;

    private String ten;
    private String moTa;

    private Double soTienMucTieu;
    private Double soTienHienTai = 0.0;

    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;

    private String bieuTuong = "🎯";
    private String maMau = "#10B981";

    private TrangThaiMucTieu trangThai = TrangThaiMucTieu.DANG_THUC_HIEN;

    @CreatedDate
    private LocalDateTime ngayTao;
}
