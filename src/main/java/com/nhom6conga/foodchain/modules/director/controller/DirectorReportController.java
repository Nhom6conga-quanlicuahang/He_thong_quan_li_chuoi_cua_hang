
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.service.DirectorReportService;
import com.nhom6conga.foodchain.modules.director.dto.RevenueByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.RevenueChartDTO;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/director/reports")
public class DirectorReportController {

    private final DirectorReportService reportService;

    public DirectorReportController(DirectorReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/revenue")
    public String revenueReport(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            @RequestParam(required = false)
            Long maKhuVuc,

            Model model) {

        LocalDate today = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = today.withDayOfMonth(1);
        }

        if (denNgay == null) {
            denNgay = today;
        }

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("maKhuVuc", maKhuVuc);
        // Thông tin layout dùng chung của phân hệ Giám đốc
        model.addAttribute("currentPage", "revenue");
        model.addAttribute("pageTitle", "Tổng quan doanh thu");
        try {
            // 1. Danh sách khu vực
            model.addAttribute(
                    "khuVucList",
                    reportService.getAllKhuVuc()
            );

            // 2. Doanh thu theo từng cửa hàng
            var revenueList = reportService.getRevenueByStore(
                    tuNgay, denNgay, maKhuVuc
            );
            model.addAttribute("paymentSummary",
                    reportService.getPaymentMethodSummary(tuNgay, denNgay, maKhuVuc));

            // 3. Tổng doanh thu
            BigDecimal tongDoanhThu = revenueList.stream()
                    .map(RevenueByStoreDTO::getTongDoanhThu)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. Tổng số hóa đơn
            long tongHoaDon = revenueList.stream()
                    .mapToLong(item -> item.getSoHoaDon() == null
                            ? 0L : item.getSoHoaDon())
                    .sum();

            // 5. Trung bình giá trị hóa đơn
            BigDecimal trungBinhHoaDon = tongHoaDon > 0
                    ? tongDoanhThu.divide(
                            BigDecimal.valueOf(tongHoaDon),
                            2,
                            RoundingMode.HALF_UP
                    )
                    : BigDecimal.ZERO;

            // 6. Tính tỷ trọng doanh thu từng cửa hàng
            Map<String, BigDecimal> tyTrongDoanhThu = new HashMap<>();

            for (RevenueByStoreDTO item : revenueList) {

                BigDecimal doanhThu = item.getTongDoanhThu() == null
                        ? BigDecimal.ZERO
                        : item.getTongDoanhThu();

                BigDecimal tyTrong = tongDoanhThu.compareTo(BigDecimal.ZERO) > 0
                        ? doanhThu.multiply(BigDecimal.valueOf(100))
                                .divide(
                                        tongDoanhThu,
                                        2,
                                        RoundingMode.HALF_UP
                                )
                        : BigDecimal.ZERO;

                tyTrongDoanhThu.put(item.getTenCuaHang(), tyTrong);
            }

            // 7. Số cửa hàng đang hoạt động theo khu vực
            Long soCuaHangHoatDong =
                    reportService.countCuaHangHoatDong(maKhuVuc);

            model.addAttribute("revenueList", revenueList);
            model.addAttribute("tongDoanhThu", tongDoanhThu);
            model.addAttribute("tongHoaDon", tongHoaDon);
            model.addAttribute("trungBinhHoaDon", trungBinhHoaDon);
            model.addAttribute("tyTrongDoanhThu", tyTrongDoanhThu);
            model.addAttribute(
                    "soCuaHangHoatDong",
                    soCuaHangHoatDong == null ? 0L : soCuaHangHoatDong
            );

        // 8. Cảnh báo giá trị hóa đơn trung bình thấp
        List<String> canhBaoHoaDonThap = new ArrayList<>();

        for (RevenueByStoreDTO item : revenueList) {
        long soHoaDon = item.getSoHoaDon() == null
                ? 0L : item.getSoHoaDon();

        BigDecimal doanhThu = item.getTongDoanhThu() == null
                ? BigDecimal.ZERO : item.getTongDoanhThu();

        if (soHoaDon > 0) {
                BigDecimal trungBinh = doanhThu.divide(
                        BigDecimal.valueOf(soHoaDon),
                        2,
                        RoundingMode.HALF_UP
                );

                if (trungBinh.compareTo(BigDecimal.valueOf(100000)) < 0) {
                canhBaoHoaDonThap.add(
                        item.getTenCuaHang()
                        + " có giá trị hóa đơn trung bình "
                        + trungBinh.toPlainString()
                        + " đồng."
                );
                }
        }
        }

        // 9. Cảnh báo phụ thuộc doanh thu một cửa hàng
        List<String> canhBaoPhuThuoc = new ArrayList<>();

        for (RevenueByStoreDTO item : revenueList) {
        BigDecimal tyTrong = tyTrongDoanhThu.getOrDefault(
                item.getTenCuaHang(),
                BigDecimal.ZERO
        );

        if (tyTrong.compareTo(BigDecimal.valueOf(40)) >= 0) {
                canhBaoPhuThuoc.add(
                        item.getTenCuaHang()
                        + " chiếm "
                        + tyTrong.toPlainString()
                        + "% tổng doanh thu."
                );
        }
        }

        // 10. Cảnh báo hàng sắp hết hạn
        Long soLoHangSapHetHan =
                reportService.countLoHangSapHetHan(maKhuVuc);

        if (soLoHangSapHetHan == null) {
        soLoHangSapHetHan = 0L;
        }

        var loHangSapHetHanList =
                reportService.getLoHangSapHetHan(maKhuVuc);

 if (loHangSapHetHanList == null) {
    loHangSapHetHanList = Collections.emptyList();
}

System.out.println("So luong lo hang: " + loHangSapHetHanList.size());

if (!loHangSapHetHanList.isEmpty()) {
    System.out.println("Ma lo: " + loHangSapHetHanList.get(0).getMaLoCode());
    System.out.println("Ma san pham: " + loHangSapHetHanList.get(0).getMaSanPhamCode());
}

model.addAttribute("loHangSapHetHanList", loHangSapHetHanList);
        // 11. Đưa dữ liệu cảnh báo vào giao diện
        model.addAttribute("canhBaoHoaDonThap", canhBaoHoaDonThap);
        model.addAttribute("canhBaoPhuThuoc", canhBaoPhuThuoc);
        model.addAttribute("soLoHangSapHetHan", soLoHangSapHetHan);

            // 8. Dữ liệu biểu đồ
            var chartList = reportService.getRevenueChart(
                    tuNgay, denNgay, maKhuVuc
            );

            long soNgay = ChronoUnit.DAYS.between(tuNgay, denNgay) + 1;

            String chartTitle;
            String chartDescription;

            if (soNgay == 1) {
                chartTitle = "Doanh thu theo giờ";
                chartDescription = "Doanh thu trong ngày "
                        + tuNgay.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        );

            } else if (soNgay <= 31) {
                chartTitle = "Doanh thu theo ngày";
                chartDescription = "Doanh thu từ "
                        + tuNgay.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        )
                        + " đến "
                        + denNgay.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        );

            } else {
                chartTitle = "Doanh thu theo tháng";
                chartDescription =
                        "Thống kê theo từng tháng trong khoảng thời gian đã chọn";
            }

            model.addAttribute("chartTitle", chartTitle);
            model.addAttribute("chartDescription", chartDescription);
            model.addAttribute("doanhThuTheoNgay", chartList);

            model.addAttribute(
                    "chartLabels",
                    chartList.stream()
                            .map(RevenueChartDTO::getNhan)
                            .toList()
            );

            model.addAttribute(
                    "chartValues",
                    chartList.stream()
                            .map(item -> item.getTongDoanhThu() == null
                                    ? BigDecimal.ZERO
                                    : item.getTongDoanhThu())
                            .toList()
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("khuVucList", Collections.emptyList());
            model.addAttribute("revenueList", Collections.emptyList());
            model.addAttribute("paymentSummary", Collections.emptyList());

            model.addAttribute("tongDoanhThu", BigDecimal.ZERO);
            model.addAttribute("tongHoaDon", 0L);
            model.addAttribute("trungBinhHoaDon", BigDecimal.ZERO);

            model.addAttribute(
                    "tyTrongDoanhThu",
                    Collections.emptyMap()
            );

            model.addAttribute("soCuaHangHoatDong", 0L);


            model.addAttribute(
                    "doanhThuTheoNgay",
                    Collections.emptyList()
            );

            model.addAttribute("chartLabels", Collections.emptyList());
            model.addAttribute("chartValues", Collections.emptyList());
            model.addAttribute("chartTitle", "Biểu đồ doanh thu");

            model.addAttribute(
                    "chartDescription",
                    "Không có dữ liệu để hiển thị"
            );
                model.addAttribute(
                        "canhBaoHoaDonThap",
                        Collections.emptyList()
                );

                model.addAttribute(
                        "canhBaoPhuThuoc",
                        Collections.emptyList()
                );

                model.addAttribute("soLoHangSapHetHan", 0L);
                model.addAttribute(
                "loHangSapHetHanList", Collections.emptyList()
                );
        }
        return "director/revenue-report";
    }
}
