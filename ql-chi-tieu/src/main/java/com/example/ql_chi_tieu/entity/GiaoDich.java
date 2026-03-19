package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "giao_dich")
@Data
public class GiaoDich {

    @Id
    private String id;

    @Indexed
    private String maNguoiDung;

    @Indexed
    private String maDanhMuc;

    private Double soTien;

    private String moTa;

    @Indexed
    private LocalDate ngayGiaoDich;

    private LoaiGiaoDich loai; // THU_NHAP, CHI_TIEU

    private List<String> nhan = new ArrayList<>(); // Tags

    @CreatedDate
    private LocalDateTime ngayTao;
}
