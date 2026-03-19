package com.example.ql_chi_tieu.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class DichVuLuuTruTep {

    private static final Set<String> DANG_TEP_HOP_LE = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    @Value("${app.upload.dir:uploads}")
    private String thuMucTaiLen;

    public String luuAnhDaiDien(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ảnh để tải lên");
        }

        if (!DANG_TEP_HOP_LE.contains(file.getContentType())) {
            throw new RuntimeException("Định dạng ảnh không hợp lệ. Chỉ hỗ trợ JPG, PNG, WEBP, GIF");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("Kích thước ảnh tối đa 5MB");
        }

        try {
            Path thuMuc = Paths.get(thuMucTaiLen).toAbsolutePath().normalize();
            Files.createDirectories(thuMuc);

            String tenGoc = file.getOriginalFilename() != null ? file.getOriginalFilename() : "avatar";
            String duoi = layDuoiTep(tenGoc);
            String tenMoi = "avatar-" + UUID.randomUUID() + duoi;

            Path tepDich = thuMuc.resolve(tenMoi).normalize();
            Files.copy(file.getInputStream(), tepDich, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + tenMoi;
        } catch (IOException e) {
            throw new RuntimeException("Tải ảnh thất bại", e);
        }
    }

    private String layDuoiTep(String tenTep) {
        int viTri = tenTep.lastIndexOf('.');
        if (viTri < 0) {
            return ".jpg";
        }
        return tenTep.substring(viTri).toLowerCase();
    }
}
