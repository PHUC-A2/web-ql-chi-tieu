package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "nguoi_dung")
@Data
public class NguoiDung {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String matKhau; // BCrypt

    private String hoVaTen;
    private String soDienThoai;
    private String anhDaiDien = "https://ui-avatars.com/api/?name=User&background=1e293b&color=d4af37&size=128";

    private VaiTro vaiTro = VaiTro.NGUOI_DUNG;

    private TrangThai trangThai = TrangThai.CHUA_XAC_THUC;

    private String donViTien = "VND";
    private String chuDe = "light"; // light, dark
    private String ngonNgu = "vi";
    private String muiGio = "Asia/Ho_Chi_Minh";

    @CreatedDate
    private LocalDateTime ngayTao;

    @LastModifiedDate
    private LocalDateTime ngayCapNhat;
}
