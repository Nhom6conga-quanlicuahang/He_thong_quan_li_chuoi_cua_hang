
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.dto.ExpenseByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.ExpenseDetailDTO;
import com.nhom6conga.foodchain.modules.director.service.DirectorExpenseService;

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
public class DirectorExpenseController {

    private final DirectorExpenseService expenseService;

    public DirectorExpenseController(
            DirectorExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping("/expense")
    public String showExpenseReport(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Model model) {

        LocalDate homNay = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = YearMonth.now().atDay(1);
        }

        if (denNgay == null) {
            denNgay = homNay;
        }

        // Lấy dữ liệu tổng hợp theo cửa hàng
        List<ExpenseByStoreDTO> expenseList =
                expenseService.getExpenseByStore(tuNgay, denNgay);

        // Lấy dữ liệu chi tiết phiếu chi
        List<ExpenseDetailDTO> expenseDetails =
                expenseService.getExpenseDetails(tuNgay, denNgay);

        // Khởi tạo tổng tiền theo từng loại chi
        BigDecimal tongChiNhaCungCap = BigDecimal.ZERO;
        BigDecimal tongChiPhiHoatDong = BigDecimal.ZERO;
        BigDecimal tongHoanTien = BigDecimal.ZERO;
        BigDecimal tongChiKhac = BigDecimal.ZERO;
        BigDecimal tongChi = BigDecimal.ZERO;

        long tongSoPhieuChi = 0;

        // Cộng dồn số liệu toàn chuỗi
        for (ExpenseByStoreDTO item : expenseList) {

            if (item.getChiNhaCungCap() != null) {
                tongChiNhaCungCap =
                        tongChiNhaCungCap.add(
                                item.getChiNhaCungCap());
            }

            if (item.getChiPhiHoatDong() != null) {
                tongChiPhiHoatDong =
                        tongChiPhiHoatDong.add(
                                item.getChiPhiHoatDong());
            }

            if (item.getHoanTien() != null) {
                tongHoanTien =
                        tongHoanTien.add(
                                item.getHoanTien());
            }

            if (item.getChiKhac() != null) {
                tongChiKhac =
                        tongChiKhac.add(
                                item.getChiKhac());
            }

            if (item.getTongChi() != null) {
                tongChi = tongChi.add(item.getTongChi());
            }

            if (item.getSoPhieuChi() != null) {
                tongSoPhieuChi += item.getSoPhieuChi();
            }
        }

        // Gửi dữ liệu sang giao diện
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        model.addAttribute("expenseList", expenseList);
        model.addAttribute("expenseDetails", expenseDetails);

        model.addAttribute("tongChiNhaCungCap", tongChiNhaCungCap);
        model.addAttribute("tongChiPhiHoatDong", tongChiPhiHoatDong);
        model.addAttribute("tongHoanTien", tongHoanTien);
        model.addAttribute("tongChiKhac", tongChiKhac);

        model.addAttribute("tongChi", tongChi);
        model.addAttribute("tongSoPhieuChi", tongSoPhieuChi);
        model.addAttribute("currentPage", "expense");
        model.addAttribute("pageTitle", "Báo cáo chi phí toàn chuỗi");
        return "director/expense-report";
    }
}
