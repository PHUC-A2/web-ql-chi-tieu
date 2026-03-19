package com.example.ql_chi_tieu.service;

import com.example.ql_chi_tieu.dto.TongQuanResponse;
import com.example.ql_chi_tieu.entity.DanhMuc;
import com.example.ql_chi_tieu.entity.LoaiGiaoDich;
import com.example.ql_chi_tieu.repository.DanhMucRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dịch vụ tổng hợp dữ liệu dashboard
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DichVuDashboard {

    private final MongoTemplate mongoTemplate;
    private final DanhMucRepository danhMucRepository;

    /**
     * Lấy tổng quan tài chính theo khoảng thời gian
     */
    public TongQuanResponse layTongQuan(String maNguoiDung, LocalDate tuNgay, LocalDate denNgay) {
        TongQuanResponse response = new TongQuanResponse();

        // Tính tổng thu/chi trong kỳ
        double tongThu = tinhTong(maNguoiDung, LoaiGiaoDich.THU_NHAP, tuNgay, denNgay);
        double tongChi = tinhTong(maNguoiDung, LoaiGiaoDich.CHI_TIEU, tuNgay, denNgay);
        double soDu = tongThu - tongChi;
        int tyLe = tongThu > 0 ? (int) ((soDu / tongThu) * 100) : 0;

        response.setTongThu(tongThu);
        response.setTongChi(tongChi);
        response.setSoDu(soDu);
        response.setTyLeTietKiem(tyLe);

        // So sánh tháng trước
        LocalDate dauThangNay = tuNgay.withDayOfMonth(1);
        LocalDate dauThangTruoc = dauThangNay.minusMonths(1);
        LocalDate cuoiThangTruoc = dauThangTruoc.withDayOfMonth(dauThangTruoc.lengthOfMonth());
        double tongThuThangTruoc = tinhTong(maNguoiDung, LoaiGiaoDich.THU_NHAP, dauThangTruoc, cuoiThangTruoc);
        double tongChiThangTruoc = tinhTong(maNguoiDung, LoaiGiaoDich.CHI_TIEU, dauThangTruoc, cuoiThangTruoc);

        TongQuanResponse.SoSanh soSanh = new TongQuanResponse.SoSanh();
        soSanh.setPhanTramThu(tinhPhanTramThayDoi(tongThuThangTruoc, tongThu));
        soSanh.setPhanTramChi(tinhPhanTramThayDoi(tongChiThangTruoc, tongChi));
        response.setSoSanhThangTruoc(soSanh);

        // Top 5 danh mục chi nhiều nhất
        response.setTopChiTieu(layTopChiTieu(maNguoiDung, tuNgay, denNgay, 5, tongChi));

        // Biểu đồ 7 ngày gần nhất
        response.setBieuDoThuChi(layBieuDo7Ngay(maNguoiDung));

        return response;
    }

    /**
     * Tổng quan tháng hiện tại (mặc định)
     */
    public TongQuanResponse layTongQuanThangNay(String maNguoiDung) {
        LocalDate dauThang = LocalDate.now().withDayOfMonth(1);
        LocalDate cuoiThang = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
        return layTongQuan(maNguoiDung, dauThang, cuoiThang);
    }

    // ────────── Private helpers ──────────

    double tinhTong(String maNguoiDung, LoaiGiaoDich loai, LocalDate tuNgay, LocalDate denNgay) {
        try {
            Aggregation agg = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("maNguoiDung").is(maNguoiDung)
                            .and("loai").is(loai.name())
                            .and("ngayGiaoDich").gte(tuNgay).lte(denNgay)),
                    Aggregation.group().sum("soTien").as("total")
            );

            AggregationResults<Document> results = mongoTemplate.aggregate(agg, "giao_dich", Document.class);
            Document doc = results.getUniqueMappedResult();
            if (doc == null) return 0.0;

            Object val = doc.get("total");
            if (val instanceof Number n) return n.doubleValue();
            return 0.0;
        } catch (Exception e) {
            log.warn("Lỗi tính tổng {}: {}", loai, e.getMessage());
            return 0.0;
        }
    }

    private List<TongQuanResponse.ThongKeTheoDanhMuc> layTopChiTieu(
            String maNguoiDung, LocalDate tuNgay, LocalDate denNgay, int top, double tongChi) {
        try {
            Aggregation agg = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("maNguoiDung").is(maNguoiDung)
                            .and("loai").is(LoaiGiaoDich.CHI_TIEU.name())
                            .and("ngayGiaoDich").gte(tuNgay).lte(denNgay)),
                    Aggregation.group("maDanhMuc").sum("soTien").as("tongTien"),
                    Aggregation.sort(Sort.by(Sort.Direction.DESC, "tongTien")),
                    Aggregation.limit(top)
            );

            AggregationResults<Document> results = mongoTemplate.aggregate(agg, "giao_dich", Document.class);
            List<TongQuanResponse.ThongKeTheoDanhMuc> danhSach = new ArrayList<>();

            for (Document doc : results.getMappedResults()) {
                String maDanhMuc = doc.getString("_id");
                Object tongtienObj = doc.get("tongTien");
                double tong = tongtienObj instanceof Number ? ((Number) tongtienObj).doubleValue() : 0.0;

                Optional<DanhMuc> danhMucOpt = danhMucRepository.findById(maDanhMuc);

                TongQuanResponse.ThongKeTheoDanhMuc item = new TongQuanResponse.ThongKeTheoDanhMuc();
                item.setTenDanhMuc(danhMucOpt.map(DanhMuc::getTen).orElse("Khác"));
                item.setBieuTuong(danhMucOpt.map(DanhMuc::getBieuTuong).orElse("📁"));
                item.setMaMau(danhMucOpt.map(DanhMuc::getMaMau).orElse("#6B7280"));
                item.setTongTien(tong);
                item.setPhanTram(tongChi > 0 ? (int) ((tong / tongChi) * 100) : 0);
                danhSach.add(item);
            }
            return danhSach;
        } catch (Exception e) {
            log.warn("Lỗi lấy top chi tiêu: {}", e.getMessage());
            return List.of();
        }
    }

    private List<TongQuanResponse.DiemBieuDo> layBieuDo7Ngay(String maNguoiDung) {
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        List<TongQuanResponse.DiemBieuDo> result = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate ngay = today.minusDays(i);
            double thu = tinhTong(maNguoiDung, LoaiGiaoDich.THU_NHAP, ngay, ngay);
            double chi = tinhTong(maNguoiDung, LoaiGiaoDich.CHI_TIEU, ngay, ngay);

            TongQuanResponse.DiemBieuDo diem = new TongQuanResponse.DiemBieuDo();
            diem.setNhan(ngay.format(formatter));
            diem.setThu(thu);
            diem.setChi(chi);
            result.add(diem);
        }
        return result;
    }

    private int tinhPhanTramThayDoi(double cu, double moi) {
        if (cu == 0) return moi > 0 ? 100 : 0;
        return (int) (((moi - cu) / cu) * 100);
    }
}
