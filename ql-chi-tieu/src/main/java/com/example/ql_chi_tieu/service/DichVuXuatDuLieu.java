package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.BoLocGiaoDich;
import com.example.ql_chi_tieu.dto.GiaoDichResponse;
import com.example.ql_chi_tieu.dto.GiaoDichRequest;
import com.example.ql_chi_tieu.dto.KetQuaImportExcelResponse;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import com.example.ql_chi_tieu.repository.DanhMucRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DichVuXuatDuLieu {

    private final DichVuGiaoDich dichVuGiaoDich;
    private final DichVuDanhMuc dichVuDanhMuc;
    private final DanhMucRepository danhMucRepository;

    public byte[] xuatExcel(String maNguoiDung, BoLocGiaoDich boLoc) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("GiaoDich");

            XSSFRow tieuDe = sheet.createRow(0);
            String[] cot = { "Ngay", "Loai", "Danh muc", "Mo ta", "So tien", "Nhan" };
            for (int i = 0; i < cot.length; i++) {
                tieuDe.createCell(i).setCellValue(cot[i]);
            }

            List<GiaoDichResponse> danhSach = layToanBoGiaoDich(maNguoiDung, boLoc);
            int hang = 1;
            for (GiaoDichResponse giaoDich : danhSach) {
                XSSFRow row = sheet.createRow(hang++);
                row.createCell(0)
                        .setCellValue(giaoDich.getNgayGiaoDich() != null ? giaoDich.getNgayGiaoDich().toString() : "");
                row.createCell(1).setCellValue(giaoDich.getLoai() != null ? giaoDich.getLoai().name() : "");
                row.createCell(2).setCellValue(giaoDich.getTenDanhMuc() != null ? giaoDich.getTenDanhMuc() : "");
                row.createCell(3).setCellValue(giaoDich.getMoTa() != null ? giaoDich.getMoTa() : "");
                row.createCell(4).setCellValue(giaoDich.getSoTien() != null ? giaoDich.getSoTien() : 0);
                row.createCell(5).setCellValue(giaoDich.getNhan() != null ? String.join(", ", giaoDich.getNhan()) : "");
            }

            for (int i = 0; i < cot.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Xuất Excel thất bại", e);
        }
    }

    public byte[] xuatPdf(String maNguoiDung, BoLocGiaoDich boLoc) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font tieuDe = new Font(Font.HELVETICA, 16, Font.BOLD);
            document.add(new Paragraph("Bao cao giao dich", tieuDe));
            document.add(new Paragraph(
                    "Ngay xuat: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            String[] headers = { "Ngay", "Loai", "Danh muc", "Mo ta", "So tien", "Nhan" };
            for (String header : headers) {
                table.addCell(taoCellTieuDe(header));
            }

            List<GiaoDichResponse> danhSach = layToanBoGiaoDich(maNguoiDung, boLoc);
            for (GiaoDichResponse giaoDich : danhSach) {
                table.addCell(giaoDich.getNgayGiaoDich() != null ? giaoDich.getNgayGiaoDich().toString() : "");
                table.addCell(giaoDich.getLoai() != null ? giaoDich.getLoai().name() : "");
                table.addCell(giaoDich.getTenDanhMuc() != null ? giaoDich.getTenDanhMuc() : "");
                table.addCell(giaoDich.getMoTa() != null ? giaoDich.getMoTa() : "");
                table.addCell(String.valueOf(giaoDich.getSoTien() != null ? giaoDich.getSoTien() : 0));
                table.addCell(giaoDich.getNhan() != null ? String.join(", ", giaoDich.getNhan()) : "");
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Xuất PDF thất bại", e);
        }
    }

    public KetQuaImportExcelResponse nhapExcel(String maNguoiDung, MultipartFile tep, LoaiGiaoDich loaiMacDinh) {
        if (tep == null || tep.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn file Excel để import");
        }

        String tenTep = tep.getOriginalFilename() == null ? "" : tep.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!tenTep.endsWith(".xlsx") && !tenTep.endsWith(".xls")) {
            throw new RuntimeException("File không đúng định dạng Excel (.xlsx hoặc .xls)");
        }

        DataFormatter dataFormatter = new DataFormatter();
        List<DanhMuc> danhMucs = dichVuDanhMuc.layTatCaDanhMuc(maNguoiDung);
        Map<String, DanhMuc> danhMucTheoId = danhMucs.stream()
                .collect(Collectors.toMap(DanhMuc::getId, dm -> dm, (a, b) -> a));

        List<DuLieuHopLeTam> danhSachTam = new ArrayList<>();
        List<String> danhSachCanhBao = new ArrayList<>();
        int tongSoBanGhi = 0;

        try (Workbook workbook = WorkbookFactory.create(tep.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                throw new RuntimeException("File Excel không có sheet dữ liệu");
            }

            int dongTieuDe = timDongTieuDe(sheet, dataFormatter);
            if (dongTieuDe < 0) {
                throw new RuntimeException("Không tìm thấy dòng tiêu đề hợp lệ trong file Excel");
            }

            Map<String, Integer> viTriCot = phanTichCot(sheet.getRow(dongTieuDe), dataFormatter);
            // Khi không nhận diện được cột theo tên chuẩn, hệ thống vẫn cố gắng map theo vị trí phổ biến.
            boSungCotTheoThuTu(viTriCot);

            for (int i = dongTieuDe + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (laDongRong(row, dataFormatter)) {
                    continue;
                }
                tongSoBanGhi++;
                List<String> canhBaoDong = new ArrayList<>();

                Double soTien = docSoTien(row, viTriCot.get("soTien"), dataFormatter, canhBaoDong);
                LocalDate ngayGiaoDich = docNgay(row, viTriCot.get("ngayGiaoDich"), dataFormatter, canhBaoDong);
                LoaiGiaoDich loai = docLoai(row, viTriCot.get("loai"), dataFormatter, loaiMacDinh, canhBaoDong);
                DanhMuc danhMuc = docDanhMuc(row, viTriCot, dataFormatter, maNguoiDung, danhMucs, danhMucTheoId, loai,
                        canhBaoDong);
                String moTa = docChuoi(row, viTriCot.get("moTa"), dataFormatter);
                List<String> nhan = tachNhan(docChuoi(row, viTriCot.get("nhan"), dataFormatter));

                if (moTa != null && moTa.length() > 500) {
                    moTa = moTa.substring(0, 500);
                    canhBaoDong.add("Mô tả vượt 500 ký tự, hệ thống đã tự cắt ngắn");
                }

                GiaoDichRequest request = new GiaoDichRequest();
                request.setSoTien(soTien);
                request.setNgayGiaoDich(ngayGiaoDich);
                request.setLoai(loai);
                request.setMaDanhMuc(danhMuc.getId());
                request.setMoTa(moTa);
                request.setNhan(nhan);
                danhSachTam.add(new DuLieuHopLeTam(i + 1, request));

                if (!canhBaoDong.isEmpty()) {
                    danhSachCanhBao.add("Dòng " + (i + 1) + ": " + String.join("; ", canhBaoDong));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể đọc file Excel", e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("File Excel không hợp lệ", e);
        }

        KetQuaImportExcelResponse ketQua = new KetQuaImportExcelResponse();
        ketQua.setTongSoBanGhi(tongSoBanGhi);
        ketQua.setSoBanGhiHopLe(danhSachTam.size());
        ketQua.setSoBanGhiLoi(0);
        ketQua.setDanhSachLoi(danhSachCanhBao);

        for (DuLieuHopLeTam item : danhSachTam) {
            dichVuGiaoDich.them(maNguoiDung, item.request());
        }

        ketQua.setThanhCong(true);
        ketQua.setThongBao("Import thành công " + danhSachTam.size()
                + " giao dịch. Hệ thống đã tự động chuẩn hóa dữ liệu không đồng nhất.");
        return ketQua;
    }

    public byte[] xuatMauNhapExcel(String maNguoiDung, LoaiGiaoDich loaiMacDinh) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheetMau = workbook.createSheet("MauImport");
            XSSFRow tieuDe = sheetMau.createRow(0);
            String[] cot = { "Ngay giao dich", "Loai", "Ten danh muc", "So tien", "Mo ta", "Nhan" };
            for (int i = 0; i < cot.length; i++) {
                tieuDe.createCell(i).setCellValue(cot[i]);
            }

            XSSFRow dongViDu = sheetMau.createRow(1);
            dongViDu.createCell(0).setCellValue(LocalDate.now().toString());
            dongViDu.createCell(1).setCellValue(loaiMacDinh != null ? loaiMacDinh.name() : LoaiGiaoDich.CHI_TIEU.name());
            dongViDu.createCell(2).setCellValue("Ăn uống");
            dongViDu.createCell(3).setCellValue(100000);
            dongViDu.createCell(4).setCellValue("Ví dụ mô tả");
            dongViDu.createCell(5).setCellValue("gia-dinh,cuoi-tuan");

            for (int i = 0; i < cot.length; i++) {
                sheetMau.autoSizeColumn(i);
            }

            XSSFSheet sheetDanhMuc = workbook.createSheet("DanhMucHopLe");
            XSSFRow tieuDeDm = sheetDanhMuc.createRow(0);
            tieuDeDm.createCell(0).setCellValue("Ma danh muc");
            tieuDeDm.createCell(1).setCellValue("Ten danh muc");
            tieuDeDm.createCell(2).setCellValue("Loai");

            List<DanhMuc> danhMucs = loaiMacDinh != null
                    ? dichVuDanhMuc.layDanhMucTheoLoai(maNguoiDung, loaiMacDinh)
                    : dichVuDanhMuc.layTatCaDanhMuc(maNguoiDung);

            int hang = 1;
            for (DanhMuc danhMuc : danhMucs) {
                XSSFRow row = sheetDanhMuc.createRow(hang++);
                row.createCell(0).setCellValue(danhMuc.getId());
                row.createCell(1).setCellValue(danhMuc.getTen());
                row.createCell(2).setCellValue(danhMuc.getLoai() != null ? danhMuc.getLoai().name() : "");
            }

            for (int i = 0; i < 3; i++) {
                sheetDanhMuc.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Xuất file mẫu import thất bại", e);
        }
    }

    private List<GiaoDichResponse> layToanBoGiaoDich(String maNguoiDung, BoLocGiaoDich boLoc) {
        return dichVuGiaoDich.layDanhSach(
                maNguoiDung,
                boLoc,
                PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "ngayGiaoDich").and(Sort.by("ngayTao"))))
                .getContent();
    }

    private PdfPCell taoCellTieuDe(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
        return cell;
    }

    private int timDongTieuDe(Sheet sheet, DataFormatter dataFormatter) {
        for (int i = 0; i <= Math.min(sheet.getLastRowNum(), 20); i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Map<String, Integer> viTriCot = phanTichCot(row, dataFormatter);
            if (viTriCot.containsKey("soTien") && viTriCot.containsKey("ngayGiaoDich")
                    && (viTriCot.containsKey("maDanhMuc") || viTriCot.containsKey("tenDanhMuc"))) {
                return i;
            }
        }
        return -1;
    }

    private Map<String, Integer> phanTichCot(Row row, DataFormatter dataFormatter) {
        Map<String, Integer> ketQua = new HashMap<>();
        Map<String, Set<String>> dongNghia = new HashMap<>();
        dongNghia.put("soTien", Set.of("sotien", "so tien", "amount", "gia tri", "giatri", "tien", "value"));
        dongNghia.put("ngayGiaoDich", Set.of("ngaygiaodich", "ngay giao dich", "date", "ngay", "transaction date"));
        dongNghia.put("maDanhMuc", Set.of("madanhmuc", "ma danh muc", "category id", "id danh muc"));
        dongNghia.put("tenDanhMuc", Set.of("tendanhmuc", "ten danh muc", "danh muc", "category", "nhom"));
        dongNghia.put("moTa", Set.of("mota", "mo ta", "description", "ghi chu", "note", "dien giai"));
        dongNghia.put("loai", Set.of("loai", "type", "loai giao dich", "transaction type", "thu chi"));
        dongNghia.put("nhan", Set.of("nhan", "tag", "tags", "label", "labels"));

        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
            String text = chuanHoaText(docChuoi(row, i, dataFormatter));
            if (text.isBlank()) {
                continue;
            }

            for (Map.Entry<String, Set<String>> item : dongNghia.entrySet()) {
                if (khopCot(text, item.getValue()) && !ketQua.containsKey(item.getKey())) {
                    ketQua.put(item.getKey(), i);
                    break;
                }
            }
        }

        return ketQua;
    }

    private boolean khopCot(String text, Set<String> dongNghia) {
        for (String mau : dongNghia) {
            String mauChuan = chuanHoaText(mau);
            if (text.equals(mauChuan) || text.contains(mauChuan) || mauChuan.contains(text)) {
                return true;
            }
        }
        return false;
    }

    private void boSungCotTheoThuTu(Map<String, Integer> viTriCot) {
        if (!viTriCot.containsKey("ngayGiaoDich")) {
            viTriCot.put("ngayGiaoDich", 0);
        }
        if (!viTriCot.containsKey("loai")) {
            viTriCot.put("loai", 1);
        }
        if (!viTriCot.containsKey("tenDanhMuc")) {
            viTriCot.put("tenDanhMuc", 2);
        }
        if (!viTriCot.containsKey("soTien")) {
            viTriCot.put("soTien", 3);
        }
        if (!viTriCot.containsKey("moTa")) {
            viTriCot.put("moTa", 4);
        }
        if (!viTriCot.containsKey("nhan")) {
            viTriCot.put("nhan", 5);
        }
    }

    private Double docSoTien(Row row, Integer cot, DataFormatter dataFormatter, List<String> canhBaoDong) {
        if (cot == null) {
            canhBaoDong.add("Không nhận diện cột số tiền, dùng giá trị mặc định 1");
            return 1d;
        }
        Cell cell = row.getCell(cot);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            canhBaoDong.add("Số tiền trống, hệ thống gán mặc định 1");
            return 1d;
        }
        try {
            double giaTri;
            if (cell.getCellType() == CellType.NUMERIC) {
                giaTri = cell.getNumericCellValue();
            } else {
                String text = dataFormatter.formatCellValue(cell);
                text = text.replaceAll("[^0-9,.-]", "").replace(",", "");
                giaTri = Double.parseDouble(text);
            }
            if (giaTri <= 0) {
                canhBaoDong.add("Số tiền <= 0, hệ thống đổi về giá trị tuyệt đối");
                giaTri = Math.abs(giaTri);
            }
            if (giaTri == 0) {
                canhBaoDong.add("Số tiền bằng 0, hệ thống gán mặc định 1");
                giaTri = 1d;
            }
            return giaTri;
        } catch (NumberFormatException e) {
            canhBaoDong.add("Số tiền không hợp lệ, hệ thống gán mặc định 1");
            return 1d;
        }
    }

    private LocalDate docNgay(Row row, Integer cot, DataFormatter dataFormatter, List<String> canhBaoDong) {
        if (cot == null) {
            canhBaoDong.add("Không nhận diện cột ngày giao dịch, dùng ngày hiện tại");
            return LocalDate.now();
        }
        Cell cell = row.getCell(cot);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            canhBaoDong.add("Ngày giao dịch trống, dùng ngày hiện tại");
            return LocalDate.now();
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        String text = dataFormatter.formatCellValue(cell).trim();
        if (text.isBlank()) {
            canhBaoDong.add("Ngày giao dịch trống, dùng ngày hiện tại");
            return LocalDate.now();
        }

        List<DateTimeFormatter> dinhDang = List.of(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("d/M/yyyy"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("d-M-yyyy"));

        for (DateTimeFormatter fmt : dinhDang) {
            try {
                return LocalDate.parse(text, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }

        canhBaoDong.add("Ngày giao dịch không đúng định dạng, dùng ngày hiện tại");
        return LocalDate.now();
    }

    private LoaiGiaoDich docLoai(Row row, Integer cot, DataFormatter dataFormatter, LoaiGiaoDich loaiMacDinh,
            List<String> canhBaoDong) {
        String text = docChuoi(row, cot, dataFormatter);
        if (text == null || text.isBlank()) {
            if (loaiMacDinh != null) {
                return loaiMacDinh;
            }
            canhBaoDong.add("Thiếu loại giao dịch, dùng mặc định CHI_TIEU");
            return LoaiGiaoDich.CHI_TIEU;
        }

        String chuanHoa = chuanHoaText(text);
        if (chuanHoa.contains("thu") || chuanHoa.contains("nhap") || chuanHoa.contains("income")) {
            return LoaiGiaoDich.THU_NHAP;
        }
        if (chuanHoa.contains("chi") || chuanHoa.contains("tieu") || chuanHoa.contains("expense")) {
            return LoaiGiaoDich.CHI_TIEU;
        }

        try {
            return LoaiGiaoDich.valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            canhBaoDong.add("Loại giao dịch không hợp lệ, dùng loại mặc định");
            return loaiMacDinh != null ? loaiMacDinh : LoaiGiaoDich.CHI_TIEU;
        }
    }

    private DanhMuc docDanhMuc(Row row, Map<String, Integer> viTriCot, DataFormatter dataFormatter, String maNguoiDung,
            List<DanhMuc> danhMucs,
            Map<String, DanhMuc> danhMucTheoId, LoaiGiaoDich loai, List<String> canhBaoDong) {
        String maDanhMuc = docChuoi(row, viTriCot.get("maDanhMuc"), dataFormatter);
        String tenDanhMuc = docChuoi(row, viTriCot.get("tenDanhMuc"), dataFormatter);

        DanhMuc danhMuc = null;
        if (maDanhMuc != null && !maDanhMuc.isBlank()) {
            danhMuc = danhMucTheoId.get(maDanhMuc.trim());
        }
        if (danhMuc == null && tenDanhMuc != null && !tenDanhMuc.isBlank()) {
            String tenChuan = chuanHoaText(tenDanhMuc);
            danhMuc = danhMucs.stream()
                    .filter(dm -> chuanHoaText(dm.getTen()).equals(tenChuan) && dm.getLoai() == loai)
                    .findFirst()
                    .orElse(null);
        }

        if (danhMuc == null && tenDanhMuc != null && !tenDanhMuc.isBlank()) {
            danhMuc = taoDanhMucImportNeuChuaCo(maNguoiDung, tenDanhMuc, loai, danhMucs, danhMucTheoId);
            canhBaoDong.add("Tạo mới danh mục '" + tenDanhMuc + "' để map dữ liệu");
        }

        if (danhMuc == null) {
            danhMuc = timDanhMucMacDinhTheoLoai(loai, danhMucs);
            if (danhMuc == null) {
                danhMuc = taoDanhMucImportNeuChuaCo(maNguoiDung, "Khác - Import", loai, danhMucs, danhMucTheoId);
            }
            canhBaoDong.add("Không xác định được danh mục, hệ thống tự map vào '" + danhMuc.getTen() + "'");
        }

        if (loai != null && danhMuc.getLoai() != loai) {
            DanhMuc thayThe = timDanhMucMacDinhTheoLoai(loai, danhMucs);
            if (thayThe == null) {
                thayThe = taoDanhMucImportNeuChuaCo(maNguoiDung, "Khác - Import", loai, danhMucs, danhMucTheoId);
            }
            canhBaoDong.add("Danh mục lệch loại, hệ thống tự map về '" + thayThe.getTen() + "'");
            return thayThe;
        }
        return danhMuc;
    }

    private DanhMuc timDanhMucMacDinhTheoLoai(LoaiGiaoDich loai, List<DanhMuc> danhMucs) {
        if (loai == null) {
            return danhMucs.isEmpty() ? null : danhMucs.get(0);
        }
        return danhMucs.stream()
                .filter(dm -> dm.getLoai() == loai)
                .findFirst()
                .orElse(null);
    }

    private DanhMuc taoDanhMucImportNeuChuaCo(String maNguoiDung, String tenDanhMucRaw, LoaiGiaoDich loai,
            List<DanhMuc> danhMucs, Map<String, DanhMuc> danhMucTheoId) {
        String tenDanhMuc = (tenDanhMucRaw == null || tenDanhMucRaw.isBlank()) ? "Khác - Import" : tenDanhMucRaw.trim();
        LoaiGiaoDich loaiDanhMuc = loai != null ? loai : LoaiGiaoDich.CHI_TIEU;

        String tenChuan = chuanHoaText(tenDanhMuc);
        DanhMuc daCo = danhMucs.stream()
                .filter(dm -> chuanHoaText(dm.getTen()).equals(tenChuan) && dm.getLoai() == loaiDanhMuc)
                .findFirst()
                .orElse(null);
        if (daCo != null) {
            return daCo;
        }

        DanhMuc moi = new DanhMuc();
        moi.setMaNguoiDung(maNguoiDung);
        moi.setTen(tenDanhMuc);
        moi.setLoai(loaiDanhMuc);
        moi.setLaDanhMucHeThong(false);
        moi.setBieuTuong("📁");
        moi.setMaMau("#6B7280");
        DanhMuc daLuu = danhMucRepository.save(moi);
        danhMucs.add(daLuu);
        danhMucTheoId.put(daLuu.getId(), daLuu);
        return daLuu;
    }

    private String docChuoi(Row row, Integer cot, DataFormatter dataFormatter) {
        if (row == null || cot == null || cot < 0) {
            return null;
        }
        Cell cell = row.getCell(cot);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        String text = dataFormatter.formatCellValue(cell);
        return text == null ? null : text.trim();
    }

    private List<String> tachNhan(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(text.split("[,;|\\n]"))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .collect(Collectors.collectingAndThen(Collectors.toCollection(LinkedHashSet::new), ArrayList::new));
    }

    private boolean laDongRong(Row row, DataFormatter dataFormatter) {
        if (row == null) {
            return true;
        }
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
            if (i < 0) {
                continue;
            }
            String text = docChuoi(row, i, dataFormatter);
            if (text != null && !text.isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String chuanHoaText(String text) {
        if (text == null) {
            return "";
        }
        String khongDau = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return khongDau.toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private record DuLieuHopLeTam(int soDong, GiaoDichRequest request) {
    }
}
