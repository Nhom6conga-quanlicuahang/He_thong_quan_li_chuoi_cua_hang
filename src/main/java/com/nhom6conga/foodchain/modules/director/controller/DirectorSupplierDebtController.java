
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.dto.SupplierDebtSummaryDTO;
import com.nhom6conga.foodchain.modules.director.service.DirectorSupplierDebtService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/director/reports")
public class DirectorSupplierDebtController {

    private final DirectorSupplierDebtService debtService;

    public DirectorSupplierDebtController(
            DirectorSupplierDebtService debtService) {
        this.debtService = debtService;
    }

    @GetMapping("/supplier-debt")
    public String supplierDebtReport(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Model model) {

        LocalDate homNay = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = homNay.withDayOfMonth(1);
        }

        if (denNgay == null) {
            denNgay = homNay;
        }

        List<SupplierDebtSummaryDTO> debtList =
                debtService.getDebtSummary(tuNgay, denNgay);

        var debtDetails =
                debtService.getDebtDetails(tuNgay, denNgay);

        // Lịch sử thanh toán lọc theo ngày thanh toán
        var paymentDetails =
                debtService.getPaymentDetails(tuNgay, denNgay);

        BigDecimal tongPhaiTra = BigDecimal.ZERO;
        BigDecimal tongDaThanhToan = BigDecimal.ZERO;
        BigDecimal tongConPhaiTra = BigDecimal.ZERO;

        long tongPhieuNhap = 0;
        long tongKhoanNo = 0;
        long soNhaCungCapConNo = 0;

        for (SupplierDebtSummaryDTO item : debtList) {

            tongPhaiTra = tongPhaiTra.add(
                    item.getTongPhaiTra() == null
                            ? BigDecimal.ZERO : item.getTongPhaiTra()
            );

            tongDaThanhToan = tongDaThanhToan.add(
                    item.getDaThanhToan() == null
                            ? BigDecimal.ZERO : item.getDaThanhToan()
            );

            tongConPhaiTra = tongConPhaiTra.add(
                    item.getConPhaiTra() == null
                            ? BigDecimal.ZERO : item.getConPhaiTra()
            );

            tongPhieuNhap += item.getSoPhieuNhap() == null
                    ? 0 : item.getSoPhieuNhap();

            tongKhoanNo += item.getSoKhoanNo() == null
                    ? 0 : item.getSoKhoanNo();

            if (item.getConPhaiTra() != null
                    && item.getConPhaiTra().compareTo(BigDecimal.ZERO) > 0) {
                soNhaCungCapConNo++;
            }
        }

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        model.addAttribute("debtList", debtList);
        model.addAttribute("debtDetails", debtDetails);
        model.addAttribute("paymentDetails", paymentDetails);

        model.addAttribute("tongPhaiTra", tongPhaiTra);
        model.addAttribute("tongDaThanhToan", tongDaThanhToan);
        model.addAttribute("tongConPhaiTra", tongConPhaiTra);

        model.addAttribute("tongPhieuNhap", tongPhieuNhap);
        model.addAttribute("tongKhoanNo", tongKhoanNo);
        model.addAttribute("soNhaCungCapConNo", soNhaCungCapConNo);
        model.addAttribute("currentPage", "supplier-debt");
        model.addAttribute("pageTitle", "Báo cáo công nợ nhà cung cấp");
        return "director/supplier-debt-report";
    }
}
