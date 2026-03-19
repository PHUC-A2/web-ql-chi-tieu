package com.example.ql_chi_tieu.dto;

import com.example.ql_chi_tieu.entity.TrangThai;
import com.example.ql_chi_tieu.entity.VaiTro;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NguoiDungAdminResponse {

    private String id;
    private String email;
    private String hoVaTen;
    private VaiTro vaiTro;
    private TrangThai trangThai;
    private LocalDateTime ngayTao;
}
