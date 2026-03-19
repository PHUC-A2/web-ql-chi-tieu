package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "danh_muc")
@Data
public class DanhMuc {

    @Id
    private String id;

    private String maNguoiDung; // null = danh mục hệ thống

    private String ten;

    private LoaiGiaoDich loai; // THU_NHAP, CHI_TIEU

    private String bieuTuong = "📁";
    private String maMau = "#3B82F6";

    private Boolean laDanhMucHeThong = false;

    @CreatedDate
    private LocalDateTime ngayTao;
}
