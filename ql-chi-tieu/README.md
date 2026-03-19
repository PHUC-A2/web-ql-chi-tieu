# MoneyLux - Hệ thống Quản lý Chi tiêu Cá nhân

README này được tổng hợp trực tiếp từ mã nguồn hiện tại để phục vụ triển khai và viết báo cáo.

## 1. Tổng quan

MoneyLux là ứng dụng web quản lý tài chính cá nhân, cho phép:
- Quản lý chi tiêu và thu nhập theo danh mục.
- Gắn nhãn (tags), lọc nâng cao, gợi ý nhãn và tag cloud.
- Quản lý mục tiêu tiết kiệm.
- Dashboard tổng quan tài chính theo kỳ.
- Quản lý hồ sơ người dùng, đổi mật khẩu, upload avatar.
- Xác thực bằng JWT (cookie HttpOnly) + OTP email.
- Xuất báo cáo giao dịch ra Excel/PDF.
- Quản trị hệ thống (Admin): xem thống kê, khóa/mở khóa tài khoản.

## 2. Công nghệ sử dụng

- Backend: Spring Boot 3.5.11, Java 21.
- Frontend: Thymeleaf, Bootstrap 5, JavaScript thuần.
- CSDL: MongoDB.
- Security: Spring Security, JWT (jjwt 0.12.6), BCrypt.
- Mail: spring-boot-starter-mail (SMTP).
- Export: Apache POI (Excel), OpenPDF (PDF).
- Khác: Lombok, Mongo Auditing, Async mail.

## 3. Kiến trúc và phân hệ

- `controller`: định nghĩa page route + REST API.
- `service`: xử lý nghiệp vụ.
- `repository`: truy vấn MongoDB.
- `entity`: mô hình dữ liệu (collection MongoDB).
- `dto`: request/response cho API.
- `cau_hinh`: security, CORS, Mongo auditing, static uploads, seed dữ liệu.
- `utils`: JWT helper, constants, lấy user hiện tại.

## 4. Chức năng hệ thống (đầy đủ)

### 4.1 Xác thực & tài khoản
- Đăng ký tài khoản.
- Gửi OTP xác thực email.
- Xác thực OTP để kích hoạt tài khoản.
- Đăng nhập, phát hành JWT cookie HttpOnly.
- Làm mới JWT (refresh token endpoint).
- Đăng xuất + thu hồi token server-side (blacklist theo `jti`).
- Quên mật khẩu bằng OTP.
- Đặt lại mật khẩu bằng OTP.

### 4.2 Dashboard
- Xem tổng quan tháng hiện tại.
- Xem tổng quan theo kỳ: `THANG_NAY`, `THANG_TRUOC`, `3_THANG`, `NAM_NAY`.
- Thống kê tổng thu, tổng chi, số dư, tỷ lệ tiết kiệm.
- So sánh với tháng trước.
- Top danh mục chi tiêu.
- Biểu đồ thu/chi 7 ngày gần nhất.

### 4.3 Danh mục
- Xem danh mục thu/chi.
- Tạo danh mục cá nhân.
- Cập nhật danh mục cá nhân.
- Xóa danh mục cá nhân (không cho xóa nếu đã có giao dịch).
- Hỗ trợ danh mục hệ thống + danh mục cá nhân cùng lúc.

### 4.4 Giao dịch (chi tiêu + thu nhập)
- Tạo giao dịch.
- Lấy danh sách giao dịch có phân trang.
- Lọc nâng cao: theo ngày, danh mục, loại, khoảng tiền, nhãn.
- Sắp xếp theo ngày, số tiền, danh mục.
- Xem chi tiết giao dịch.
- Cập nhật giao dịch.
- Xóa giao dịch.
- Gợi ý nhãn từ lịch sử.
- Thống kê nhãn (tag cloud).
- Xuất dữ liệu Excel.
- Xuất dữ liệu PDF.

### 4.5 Mục tiêu tiết kiệm
- Tạo mục tiêu.
- Xem danh sách mục tiêu.
- Xem chi tiết mục tiêu.
- Cập nhật mục tiêu.
- Cập nhật số tiền hiện tại.
- Đánh dấu hoàn thành.
- Xóa mục tiêu.
- Tự động chuyển trạng thái `HOAN_THANH` khi số tiền hiện tại >= số tiền mục tiêu.

### 4.6 Hồ sơ người dùng
- Xem trang hồ sơ.
- Cập nhật thông tin cá nhân.
- Đổi mật khẩu.
- Upload ảnh đại diện (JPG/PNG/WEBP/GIF, tối đa 5MB).

### 4.7 Quản trị (Admin)
- Xem trang admin.
- Thống kê hệ thống (tổng user, user hoạt động, user bị khóa, tổng giao dịch).
- Tìm kiếm/phân trang danh sách người dùng.
- Khóa tài khoản người dùng.
- Mở khóa tài khoản người dùng.

### 4.8 Bảo mật & hệ thống
- JWT ký HMAC-SHA256, có `jti` để revoke.
- Blacklist token theo collection `token_thu_hoi` + TTL theo hạn token.
- Security stateless (không session server).
- CORS cấu hình theo property.
- Mongo Auditing cho `@CreatedDate`, `@LastModifiedDate`.
- Seed dữ liệu lần chạy đầu: admin mặc định + danh mục hệ thống.

## 5. Danh sách endpoint (đầy đủ, theo mã nguồn hiện tại)

Ghi chú:
- `Auth`: Public = không cần đăng nhập; User = cần JWT hợp lệ; Admin = cần role `QUAN_TRI`.
- API lỗi nghiệp vụ thường trả `400` với body `{ "loi": "..." }`.

### 5.1 Trang (HTML Routes)

| Method | Path | Auth | Mô tả |
|---|---|---|---|
| GET | `/` | Public | Trang chủ; nếu đã đăng nhập thì redirect `/dashboard`. |
| GET | `/dashboard` | User | Trang dashboard tổng quan. |
| GET | `/chi-tieu` | User | Trang quản lý chi tiêu. |
| GET | `/thu-nhap` | User | Trang quản lý thu nhập. |
| GET | `/muc-tieu` | User | Trang mục tiêu tiết kiệm. |
| GET | `/danh-muc` | User | Trang quản lý danh mục. |
| GET | `/profile` | User | Trang hồ sơ cá nhân. |
| GET | `/admin` | Admin | Trang quản trị hệ thống. |
| GET | `/auth/login` | Public | Trang đăng nhập. |
| GET | `/auth/register` | Public | Trang đăng ký. |
| GET | `/auth/verify` | Public | Trang nhập OTP xác thực email. |
| GET | `/auth/forgot-password` | Public | Trang quên mật khẩu. |
| GET | `/auth/reset-password` | Public | Trang đặt lại mật khẩu. |
| GET | `/auth/logout` | User | Đăng xuất, thu hồi token, xóa cookie, redirect `/`. |

### 5.2 Auth API (`/auth/*`)

| Method | Path | Auth | Request | Response chính |
|---|---|---|---|---|
| POST | `/auth/register` | Public | `DangKyRequest` | `{thanhCong, thongBao, email}` |
| POST | `/auth/verify-otp` | Public | `XacThucOTPRequest` | `DangNhapResponse` + set JWT cookie |
| POST | `/auth/resend-otp` | Public | `{email}` | `{thongBao}` |
| POST | `/auth/forgot-password` | Public | `QuenMatKhauRequest` | `{thongBao, email}` |
| POST | `/auth/resend-reset-otp` | Public | `{email}` | `{thongBao}` |
| POST | `/auth/reset-password` | Public | `DatLaiMatKhauRequest` | `{thongBao}` |
| POST | `/auth/login` | Public | `DangNhapRequest` | `DangNhapResponse` + set JWT cookie |
| POST | `/auth/refresh-token` | User | none | `{thanhCong: true}` + set JWT cookie mới |

### 5.3 Dashboard API

| Method | Path | Auth | Query params | Response |
|---|---|---|---|---|
| GET | `/api/dashboard/tong-quan` | User | `kyBaoCao` = `THANG_NAY` (default) / `THANG_TRUOC` / `3_THANG` / `NAM_NAY` | `TongQuanResponse` |

### 5.4 Danh mục API

| Method | Path | Auth | Request/Params | Response |
|---|---|---|---|---|
| GET | `/api/danh-muc` | User | `loai` (optional: `THU_NHAP` / `CHI_TIEU`) | `List<DanhMuc>` |
| POST | `/api/danh-muc` | User | `DanhMucRequest` | `DanhMuc` |
| PUT | `/api/danh-muc/{id}` | User | `DanhMucRequest` | `DanhMuc` |
| DELETE | `/api/danh-muc/{id}` | User | path `id` | `{thongBao}` |

### 5.5 Giao dịch API

| Method | Path | Auth | Request/Params | Response |
|---|---|---|---|---|
| POST | `/api/giao-dich` | User | `GiaoDichRequest` | `GiaoDichResponse` |
| GET | `/api/giao-dich` | User | `BoLocGiaoDich` + `page,size,sortBy,sortDir,tuSoTien,denSoTien` | `Page<GiaoDichResponse>` |
| GET | `/api/giao-dich/{id}` | User | path `id` | `GiaoDichResponse` |
| PUT | `/api/giao-dich/{id}` | User | `GiaoDichRequest` | `GiaoDichResponse` |
| DELETE | `/api/giao-dich/{id}` | User | path `id` | `{thongBao}` |
| GET | `/api/giao-dich/tags-goi-y` | User | `tuKhoa` (optional), `gioiHan` (optional), `loai` (optional) | `List<String>` |
| GET | `/api/giao-dich/tags-thong-ke` | User | `gioiHan` (optional), `loai` (optional) | `List<ThongKeNhanResponse>` |
| GET | `/api/giao-dich/export/excel` | User | `BoLocGiaoDich` | File `.xlsx` |
| GET | `/api/giao-dich/export/pdf` | User | `BoLocGiaoDich` | File `.pdf` |

### 5.6 Mục tiêu API

| Method | Path | Auth | Request/Params | Response |
|---|---|---|---|---|
| POST | `/api/muc-tieu` | User | `MucTieuRequest` | `MucTieu` |
| GET | `/api/muc-tieu` | User | none | `List<MucTieu>` |
| GET | `/api/muc-tieu/{id}` | User | path `id` | `MucTieu` |
| PUT | `/api/muc-tieu/{id}` | User | `MucTieuRequest` | `MucTieu` |
| PATCH | `/api/muc-tieu/{id}/so-tien` | User | `{soTienHienTai}` | `MucTieu` |
| PATCH | `/api/muc-tieu/{id}/hoan-thanh` | User | path `id` | `MucTieu` |
| DELETE | `/api/muc-tieu/{id}` | User | path `id` | `{thongBao}` |

### 5.7 Profile API

| Method | Path | Auth | Request | Response |
|---|---|---|---|---|
| PUT | `/api/profile` | User | `CapNhatProfilRequest` | `{thongBao, hoVaTen}` |
| POST | `/api/profile/avatar` | User | `multipart/form-data` field `file` | `{thongBao, anhDaiDien}` |
| POST | `/api/profile/doi-mat-khau` | User | `DoiMatKhauRequest` | `{thongBao}` |

### 5.8 Admin API

| Method | Path | Auth | Request/Params | Response |
|---|---|---|---|---|
| GET | `/api/admin/thong-ke` | Admin | none | `{tongNguoiDung, tongHoatDong, tongBiKhoa, tongGiaoDich}` |
| GET | `/api/admin/nguoi-dung` | Admin | `tuKhoa` (optional), `page` (default 0), `size` (default 10) | `Page<NguoiDungAdminResponse>` |
| POST | `/api/admin/nguoi-dung/{id}/khoa` | Admin | path `id` | `{thongBao}` |
| POST | `/api/admin/nguoi-dung/{id}/mo-khoa` | Admin | path `id` | `{thongBao}` |

### 5.9 Static/Public resources

| Method | Path pattern | Auth | Mô tả |
|---|---|---|---|
| GET | `/css/**`, `/js/**`, `/images/**`, `/fonts/**`, `/favicon.ico`, `/error` | Public | Tài nguyên tĩnh hệ thống |
| GET | `/uploads/**` | Public | Ảnh upload người dùng |

## 6. DTO request/response quan trọng

### 6.1 Request DTO
- `DangKyRequest`: `email`, `matKhau`, `xacNhanMatKhau`, `hoVaTen`.
- `DangNhapRequest`: `email`, `matKhau`.
- `XacThucOTPRequest`: `email`, `maOTP(6 chữ số)`.
- `QuenMatKhauRequest`: `email`.
- `DatLaiMatKhauRequest`: `email`, `maOTP`, `matKhauMoi`, `xacNhanMatKhauMoi`.
- `DoiMatKhauRequest`: `matKhauHienTai`, `matKhauMoi`, `xacNhanMatKhauMoi`.
- `CapNhatProfilRequest`: `hoVaTen`, `soDienThoai`, `donViTien`, `chuDe`, `ngonNgu`, `muiGio`.
- `DanhMucRequest`: `ten`, `loai`, `bieuTuong`, `maMau`.
- `GiaoDichRequest`: `soTien`, `maDanhMuc`, `moTa`, `ngayGiaoDich`, `loai`, `nhan[]`.
- `BoLocGiaoDich`: `tuNgay`, `denNgay`, `maDanhMuc`, `loai`, `soTienMin`, `soTienMax`, `nhan`.
- `MucTieuRequest`: `ten`, `moTa`, `soTienMucTieu`, `soTienHienTai`, `ngayBatDau`, `ngayKetThuc`, `bieuTuong`, `maMau`.

### 6.2 Response DTO
- `DangNhapResponse`: `token`, `email`, `hoVaTen`, `anhDaiDien`, `vaiTro`.
- `GiaoDichResponse`: thông tin giao dịch + thông tin danh mục hiển thị.
- `TongQuanResponse`: tổng quan + so sánh + top chi tiêu + dữ liệu biểu đồ.
- `ThongKeNhanResponse`: `nhan`, `soLan`.
- `NguoiDungAdminResponse`: thông tin người dùng cho admin.

## 7. CSDL MongoDB (collections/bảng dữ liệu đầy đủ)

Tên database mặc định: `ql_chi_tieu`.

### 7.1 Collection `nguoi_dung`

Mô tả: lưu tài khoản người dùng và cài đặt cá nhân.

Trường:
- `id` (String, PK).
- `email` (String, unique index).
- `matKhau` (String, BCrypt hash).
- `hoVaTen` (String).
- `soDienThoai` (String).
- `anhDaiDien` (String URL).
- `vaiTro` (Enum: `NGUOI_DUNG`, `QUAN_TRI`).
- `trangThai` (Enum: `CHUA_XAC_THUC`, `HOAT_DONG`, `BI_KHOA`).
- `donViTien` (String, mặc định `VND`).
- `chuDe` (String, `light|dark`).
- `ngonNgu` (String, mặc định `vi`).
- `muiGio` (String, mặc định `Asia/Ho_Chi_Minh`).
- `ngayTao` (LocalDateTime, `@CreatedDate`).
- `ngayCapNhat` (LocalDateTime, `@LastModifiedDate`).

Index:
- Unique: `email`.

### 7.2 Collection `danh_muc`

Mô tả: danh mục hệ thống và danh mục cá nhân.

Trường:
- `id` (String, PK).
- `maNguoiDung` (String, null nếu danh mục hệ thống).
- `ten` (String).
- `loai` (Enum: `THU_NHAP`, `CHI_TIEU`).
- `bieuTuong` (String emoji).
- `maMau` (String mã màu).
- `laDanhMucHeThong` (Boolean).
- `ngayTao` (LocalDateTime).

### 7.3 Collection `giao_dich`

Mô tả: giao dịch thu/chi.

Trường:
- `id` (String, PK).
- `maNguoiDung` (String, indexed).
- `maDanhMuc` (String, indexed).
- `soTien` (Double).
- `moTa` (String).
- `ngayGiaoDich` (LocalDate, indexed).
- `loai` (Enum: `THU_NHAP`, `CHI_TIEU`).
- `nhan` (List<String> tags).
- `ngayTao` (LocalDateTime).

Index:
- `maNguoiDung`.
- `maDanhMuc`.
- `ngayGiaoDich`.

### 7.4 Collection `muc_tieu`

Mô tả: mục tiêu tiết kiệm theo user.

Trường:
- `id` (String, PK).
- `maNguoiDung` (String).
- `ten` (String).
- `moTa` (String).
- `soTienMucTieu` (Double).
- `soTienHienTai` (Double).
- `ngayBatDau` (LocalDate).
- `ngayKetThuc` (LocalDate).
- `bieuTuong` (String emoji).
- `maMau` (String mã màu).
- `trangThai` (Enum: `DANG_THUC_HIEN`, `HOAN_THANH`, `DA_HUY`).
- `ngayTao` (LocalDateTime).

### 7.5 Collection `ma_otp`

Mô tả: mã OTP xác thực email/đặt lại mật khẩu.

Trường:
- `id` (String, PK).
- `email` (String).
- `maOTP` (String 6 ký tự số).
- `loai` (Enum: `XAC_THUC_EMAIL`, `DAT_LAI_MAT_KHAU`).
- `ngayTao` (LocalDateTime).
- `thoiDiemHetHan` (LocalDateTime, TTL).

Index:
- TTL: `thoiDiemHetHan` với `expireAfter = 600s`.

### 7.6 Collection `token_thu_hoi`

Mô tả: blacklist token JWT đã logout.

Trường:
- `id` (String, PK).
- `jti` (String, unique index).
- `email` (String).
- `ngayTao` (LocalDateTime).
- `thoiDiemHetHan` (LocalDateTime, TTL).

Index:
- Unique: `jti`.
- TTL: `thoiDiemHetHan` với `expireAfter = 0s` (xóa khi tới hạn).

## 8. Quan hệ dữ liệu và ràng buộc nghiệp vụ

- `nguoi_dung (1) - (n) danh_muc` qua `danh_muc.maNguoiDung` (null nếu hệ thống).
- `nguoi_dung (1) - (n) giao_dich` qua `giao_dich.maNguoiDung`.
- `danh_muc (1) - (n) giao_dich` qua `giao_dich.maDanhMuc`.
- `nguoi_dung (1) - (n) muc_tieu` qua `muc_tieu.maNguoiDung`.
- `ma_otp` gắn theo `email`.
- `token_thu_hoi` gắn theo `jti` + `email`.

Ràng buộc chính:
- Không sửa/xóa danh mục hệ thống.
- Không xóa danh mục nếu đã có giao dịch.
- Chỉ chủ sở hữu được xem/sửa/xóa dữ liệu của mình.
- User bị khóa không thể đăng nhập hoặc đặt lại mật khẩu.
- OTP hết hạn sau 10 phút.

## 9. Seed dữ liệu mặc định khi khởi động

Tại `KhoiTaoDuLieu`:
- Tạo admin mặc định nếu chưa tồn tại (`app.admin.*`).
- Tạo danh mục hệ thống mặc định:
  - Chi tiêu: Ăn uống, Di chuyển, Nhà ở, Y tế, Giáo dục, Giải trí, Hóa đơn, Mua sắm.
  - Thu nhập: Lương, Thưởng, Freelance, Đầu tư.

## 10. Cấu hình môi trường

## 10.1 Cấu hình chính (`application.yml`)
- MongoDB: `spring.data.mongodb.uri`.
- Mail SMTP: `spring.mail.*`.
- JWT validity: `app.security.jwt.token-validity-seconds`.
- CORS origins: `app.security.cors.allowed-origins`.
- Upload dir: `app.upload.dir`.
- Admin seed: `app.admin.email`, `app.admin.password`, `app.admin.hoTen`.
- Remember-me key: `app.remember-me.key`.

## 10.2 Biến môi trường nên dùng khi triển khai
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`.
- `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD`, `APP_ADMIN_HOTEN`.
- `APP_REMEMBER_ME_KEY`.
- `APP_JWT_VALIDITY_SECONDS`.
- `APP_CORS_ALLOWED_ORIGINS`.
- `APP_UPLOAD_DIR`.

Lưu ý bảo mật:
- Không commit tài khoản/mật khẩu thật vào git.
- Nên dùng biến môi trường hoặc secret manager.

## 11. Hướng dẫn cài đặt và chạy

### 11.1 Yêu cầu
- Java 21.
- Maven 3.8+ (hoặc dùng Maven Wrapper `mvnw`).
- MongoDB đang chạy.

### 11.2 Chạy local

1) Vào thư mục dự án:

```bash
cd ql-chi-tieu
```

2) Chạy ứng dụng:

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

3) Truy cập:
- `http://localhost:8080`

### 11.3 Chạy test

```bash
./mvnw test
```

### 11.4 Build artifact

```bash
./mvnw clean package
```

## 12. Quyền truy cập

- Public: `/`, `/auth/**`, static resources, `/uploads/**`.
- User đăng nhập: toàn bộ chức năng người dùng.
- Admin: thêm quyền `/admin/**` và API admin.

## 13. Luồng nghiệp vụ chính

### 13.1 Đăng ký và kích hoạt
1. Người dùng đăng ký.
2. Hệ thống tạo user trạng thái `CHUA_XAC_THUC`.
3. Gửi OTP email.
4. Người dùng xác thực OTP.
5. Kích hoạt tài khoản (`HOAT_DONG`) + auto login.

### 13.2 Đăng nhập/đăng xuất
1. Đăng nhập hợp lệ -> cấp JWT cookie.
2. Frontend gọi refresh token định kỳ.
3. Logout -> lưu `jti` vào blacklist `token_thu_hoi`.
4. Filter từ chối token đã thu hồi.

### 13.3 Quản lý giao dịch
1. Tạo/cập nhật/xóa giao dịch theo user.
2. Dashboard tổng hợp từ collection `giao_dich`.
3. Tag cloud/gợi ý tags dùng aggregation MongoDB.
4. Export lấy dữ liệu theo bộ lọc hiện tại.

## 14. Roadmap (Readmap) đề xuất cho báo cáo

### Giai đoạn 1 (Hoàn thiện chất lượng)
- Bổ sung test tích hợp cho toàn bộ API (auth, giao dịch, mục tiêu, admin).
- Thêm test UI/flow quan trọng (đăng ký OTP, export, upload avatar).
- Bổ sung audit log cho thao tác nhạy cảm (khóa user, đổi mật khẩu).

### Giai đoạn 2 (Nâng cao bảo mật)
- Tách access token/refresh token đúng chuẩn (rotation + revoke).
- Bổ sung rate limit cho endpoint auth/OTP.
- Bổ sung CSRF strategy phù hợp nếu mở rộng cookie-based API ngoài same-site.

### Giai đoạn 3 (Mở rộng nghiệp vụ)
- Báo cáo nâng cao theo tháng/quý/năm và dự báo dòng tiền.
- Ngân sách theo danh mục + cảnh báo vượt ngân sách.
- Hỗ trợ đa ngôn ngữ đầy đủ (i18n message bundles).
- Đồng bộ cloud storage cho avatar (S3/MinIO).

### Giai đoạn 4 (Vận hành)
- Docker hóa + pipeline CI/CD.
- Giám sát ứng dụng (metrics, tracing, alert).
- Sao lưu và chiến lược phục hồi MongoDB.

## 15. Danh sách file backend quan trọng

- Entry point: `src/main/java/com/example/ql_chi_tieu/QlChiTieuApplication.java`
- Security config: `src/main/java/com/example/ql_chi_tieu/cau_hinh/CauHinhBaoMat.java`
- JWT filter: `src/main/java/com/example/ql_chi_tieu/cau_hinh/JwtAuthFilter.java`
- Auth controller: `src/main/java/com/example/ql_chi_tieu/controller/XacThucController.java`
- Transaction controller: `src/main/java/com/example/ql_chi_tieu/controller/GiaoDichController.java`
- Goal controller: `src/main/java/com/example/ql_chi_tieu/controller/MucTieuController.java`
- Category controller: `src/main/java/com/example/ql_chi_tieu/controller/DanhMucController.java`
- Dashboard controller: `src/main/java/com/example/ql_chi_tieu/controller/DashboardController.java`
- Profile controller: `src/main/java/com/example/ql_chi_tieu/controller/ProfilController.java`
- Admin controller: `src/main/java/com/example/ql_chi_tieu/controller/AdminController.java`

---

Nếu dùng README này làm tài liệu báo cáo, bạn có thể tách thêm thành các mục: yêu cầu chức năng, yêu cầu phi chức năng, thiết kế CSDL, thiết kế API, kiểm thử, và kế hoạch phát triển theo roadmap ở trên.
