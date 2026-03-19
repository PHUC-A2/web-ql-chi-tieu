package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DanhMucRequest {

    @NotBlank(message = "Tên danh mục không được để trống")
    private String ten;

    @NotNull(message = "Loại giao dịch không được để trống")
    private LoaiGiaoDich loai;

    private String bieuTuong = "📁";
    private String maMau = "#3B82F6";
}
