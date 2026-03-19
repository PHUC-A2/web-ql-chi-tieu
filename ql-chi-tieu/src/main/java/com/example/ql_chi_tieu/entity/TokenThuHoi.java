package com.example.ql_chi_tieu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "token_thu_hoi")
@Data
public class TokenThuHoi {

    @Id
    private String id;

    @Indexed(unique = true)
    private String jti;

    private String email;

    @CreatedDate
    private LocalDateTime ngayTao;

    @Indexed(expireAfter = "0s")
    private LocalDateTime thoiDiemHetHan;
}
