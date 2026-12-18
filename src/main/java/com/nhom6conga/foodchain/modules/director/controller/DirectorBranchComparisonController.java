
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.dto.BranchFinancialComparisonDTO;
import com.nhom6conga.foodchain.modules.director.service.DirectorBranchComparisonService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/director")
public class DirectorBranchComparisonController {

    private final DirectorBranchComparisonService service;

    public DirectorBranchComparisonController(
            DirectorBranchComparisonService service) {
        this.service = service;
    }

    @GetMapping("/branch-comparison")
    public String branchComparison(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Model model) {

        LocalDate today = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = today.withDayOfMonth(1);
        }

        if (denNgay == null) {
            denNgay = today;
        }

        List<BranchFinancialComparisonDTO> branchList =
                service.compareBranches(tuNgay, denNgay);

        BigDecimal tongDoanhThu = branchList.stream()
                .map(BranchFinancialComparisonDTO::getDoanhThu)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tongGiaVon = branchList.stream()
                .map(BranchFinancialComparisonDTO::getGiaVon)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tongChiPhi = branchList.stream()
                .map(BranchFinancialComparisonDTO::getChiPhi)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long soChiNhanhThieuGiaVon = branchList.stream()
                .filter(item -> item.getSoDongThieuGiaVon() > 0)
                .count();

        boolean duDuLieuGiaVon = soChiNhanhThieuGiaVon == 0;

        BigDecimal tongLoiNhuanGop = duDuLieuGiaVon
                ? tongDoanhThu.subtract(tongGiaVon)
                : null;

        BigDecimal tongLoiNhuanTamTinh = duDuLieuGiaVon
                ? tongLoiNhuanGop.subtract(tongChiPhi)
                : null;

        List<BranchFinancialComparisonDTO> rankedBranches =
                branchList.stream()
                        .filter(item -> item.getLoiNhuanTamTinh() != null)
                        .sorted(Comparator.comparing(
                                BranchFinancialComparisonDTO::getLoiNhuanTamTinh
                        ).reversed())
                        .toList();

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        model.addAttribute("branchList", branchList);
        model.addAttribute("rankedBranches", rankedBranches);

        model.addAttribute("tongDoanhThu", tongDoanhThu);
        model.addAttribute("tongGiaVon", tongGiaVon);
        model.addAttribute("tongChiPhi", tongChiPhi);
        model.addAttribute("tongLoiNhuanGop", tongLoiNhuanGop);
        model.addAttribute("tongLoiNhuanTamTinh", tongLoiNhuanTamTinh);

        model.addAttribute("duDuLieuGiaVon", duDuLieuGiaVon);
        model.addAttribute("soChiNhanhThieuGiaVon",
                soChiNhanhThieuGiaVon);
        model.addAttribute("currentPage", "branch-comparison");
        model.addAttribute("pageTitle", "So sánh hiệu quả tài chính chi nhánh");
        return "director/branch-comparison";
    }
}
