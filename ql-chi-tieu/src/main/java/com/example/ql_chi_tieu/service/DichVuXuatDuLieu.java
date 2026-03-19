package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.BoLocGiaoDich;
import com.example.ql_chi_tieu.dto.GiaoDichResponse;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuXuatDuLieu {

    private final DichVuGiaoDich dichVuGiaoDich;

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
}
