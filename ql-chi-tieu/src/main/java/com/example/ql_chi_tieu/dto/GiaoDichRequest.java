package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class GiaoDichRequest {

    @NotNull(message = "Số tiền không được để trống")
    @Positive(message = "Số tiền phải lớn hơn 0")
    private Double soTien;

    @NotBlank(message = "Danh mục không được để trống")
    private String maDanhMuc;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String moTa;

    @NotNull(message = "Ngày giao dịch không được để trống")
    private LocalDate ngayGiaoDich;

    @NotNull(message = "Loại giao dịch không được để trống")
    private LoaiGiaoDich loai;

    private List<String> nhan;
}
