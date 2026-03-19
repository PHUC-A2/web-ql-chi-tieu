package com.example.ql_chi_tieu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class MucTieuRequest {

    @NotBlank(message = "Tên mục tiêu không được để trống")
    private String ten;

    private String moTa;

    @NotNull(message = "Số tiền mục tiêu không được để trống")
    @Positive(message = "Số tiền phải lớn hơn 0")
    private Double soTienMucTieu;

    private Double soTienHienTai = 0.0;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayBatDau;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayKetThuc;

    private String bieuTuong = "🎯";
    private String maMau = "#10B981";
}
