package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ma_otp")
@Data
public class MaOTP {

    @Id
    private String id;

    private String email;
    private String maOTP; // 6 digits

    private LoaiOTP loai; // XAC_THUC_EMAIL, DAT_LAI_MAT_KHAU

    @CreatedDate
    private LocalDateTime ngayTao;

    @Indexed(expireAfter = "600s") // Tự động xóa sau 10 phút
    private LocalDateTime thoiDiemHetHan;
}
