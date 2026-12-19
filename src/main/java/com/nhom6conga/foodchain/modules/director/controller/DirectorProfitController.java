
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.dto.ProfitByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.ProfitByDateDTO;

import com.nhom6conga.foodchain.modules.director.service.DirectorProfitService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequestMapping("/director/reports")
public class DirectorProfitController {

    private final DirectorProfitService directorProfitService;

    public DirectorProfitController(
            DirectorProfitService directorProfitService) {
        this.directorProfitService = directorProfitService;
    }

    @GetMapping("/profit")
    public String showProfitReport(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Model model) {

        // Mặc định: từ đầu tháng đến ngày hiện tại
        LocalDate homNay = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = YearMonth.now().atDay(1);
        }

        if (denNgay == null) {
            denNgay = homNay;
        }

        // Lấy dữ liệu báo cáo
        List<ProfitByStoreDTO> profitList =
                directorProfitService.getProfitByStore(tuNgay, denNgay);

        // Lấy dữ liệu biểu đồ theo từng ngày
        List<ProfitByDateDTO> profitByDate =
                directorProfitService.getProfitByDate(tuNgay, denNgay);

        model.addAttribute("profitByDate", profitByDate);
        // Khởi tạo tổng số liệu toàn chuỗi
        BigDecimal tongDoanhThu = BigDecimal.ZERO;
        BigDecimal tongGiaVon = BigDecimal.ZERO;

        BigDecimal tongChiPhiThueMatBang = BigDecimal.ZERO;
        BigDecimal tongChiPhiDienNuoc = BigDecimal.ZERO;
        BigDecimal tongChiPhiKhac = BigDecimal.ZERO;
        BigDecimal tongChiPhi = BigDecimal.ZERO;

        long tongDongThieuGiaVon = 0;

        // Cộng dồn số liệu từng cửa hàng
        for (ProfitByStoreDTO item : profitList) {

            if (item.getDoanhThu() != null) {
                tongDoanhThu = tongDoanhThu.add(item.getDoanhThu());
            }

            if (item.getGiaVon() != null) {
                tongGiaVon = tongGiaVon.add(item.getGiaVon());
            }

            if (item.getChiPhiThueMatBang() != null) {
                tongChiPhiThueMatBang =
                        tongChiPhiThueMatBang.add(
                                item.getChiPhiThueMatBang());
            }

            if (item.getChiPhiDienNuoc() != null) {
                tongChiPhiDienNuoc =
                        tongChiPhiDienNuoc.add(
                                item.getChiPhiDienNuoc());
            }

            if (item.getChiPhiKhac() != null) {
                tongChiPhiKhac =
                        tongChiPhiKhac.add(
                                item.getChiPhiKhac());
            }

            if (item.getChiPhiHoatDong() != null) {
                tongChiPhi = tongChiPhi.add(
                        item.getChiPhiHoatDong());
            }

            if (item.getSoDongThieuGiaVon() != null) {
                tongDongThieuGiaVon +=
                        item.getSoDongThieuGiaVon();
            }
        }

        // Tính lợi nhuận
        // Chỉ công bố lợi nhuận khi không thiếu giá vốn
        BigDecimal tongLoiNhuanGop = null;
        BigDecimal tongLoiNhuanTamTinh = null;

        if (tongDongThieuGiaVon == 0) {

            tongLoiNhuanGop =
                    tongDoanhThu.subtract(tongGiaVon);

            tongLoiNhuanTamTinh =
                    tongLoiNhuanGop.subtract(tongChiPhi);
        }

        // Đưa dữ liệu sang giao diện
        model.addAttribute("profitList", profitList);

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        // Tổng doanh thu và giá vốn
        model.addAttribute("tongDoanhThu", tongDoanhThu);
        model.addAttribute("tongGiaVon", tongGiaVon);

        // Tổng chi phí theo từng loại
        model.addAttribute(
                "tongChiPhiThueMatBang",
                tongChiPhiThueMatBang);

        model.addAttribute(
                "tongChiPhiDienNuoc",
                tongChiPhiDienNuoc);

        model.addAttribute(
                "tongChiPhiKhac",
                tongChiPhiKhac);

        model.addAttribute("tongChiPhi", tongChiPhi);

        // Tổng lợi nhuận
        model.addAttribute(
                "tongLoiNhuanGop",
                tongLoiNhuanGop);

        model.addAttribute(
                "tongLoiNhuanTamTinh",
                tongLoiNhuanTamTinh);

        model.addAttribute(
                "tongDongThieuGiaVon",
                tongDongThieuGiaVon);

        model.addAttribute("currentPage", "profit");
        model.addAttribute("pageTitle", "Báo cáo lợi nhuận");
        return "director/profit-report";
    }
}
