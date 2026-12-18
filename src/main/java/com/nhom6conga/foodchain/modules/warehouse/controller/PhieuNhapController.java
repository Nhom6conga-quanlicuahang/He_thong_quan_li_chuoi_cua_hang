package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.service.PhieuNhapService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse/phieu-nhap")
public class PhieuNhapController {

    private final PhieuNhapService phieuNhapService;

    public PhieuNhapController(
            PhieuNhapService phieuNhapService) {
        this.phieuNhapService = phieuNhapService;
    }

    // Hiển thị danh sách phiếu nhập chờ duyệt
    @GetMapping("/cho-duyet")
    public String danhSachChoDuyet(Model model) {

        model.addAttribute(
                "dsPhieuNhap",
                phieuNhapService.getPhieuNhapChoDuyet()
        );

        return "warehouse/phieu-nhap-cho-duyet";
    }

    // Duyệt phiếu nhập
    @PostMapping("/duyet/{maPhieuNhap}")
    public String duyetPhieuNhap(
            @PathVariable Long maPhieuNhap,
            RedirectAttributes redirectAttributes) {

        try {
            phieuNhapService.duyetPhieuNhap(maPhieuNhap);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Duyệt phiếu nhập thành công!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse/phieu-nhap/cho-duyet";
    }

    // Từ chối phiếu nhập
    @PostMapping("/tu-choi/{maPhieuNhap}")
    public String tuChoiPhieuNhap(
            @PathVariable Long maPhieuNhap,
            RedirectAttributes redirectAttributes) {

        try {
            phieuNhapService.tuChoiPhieuNhap(maPhieuNhap);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã từ chối phiếu nhập!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse/phieu-nhap/cho-duyet";
    }

    // Xem chi tiết phiếu nhập
    @GetMapping("/chi-tiet/{maPhieuNhap}")
    public String xemChiTiet(
            @PathVariable Long maPhieuNhap,
            Model model) {

        model.addAttribute(
                "maPhieuNhap",
                maPhieuNhap
        );

        model.addAttribute(
                "dsChiTiet",
                phieuNhapService.getChiTietPhieuNhap(maPhieuNhap)
        );

        return "warehouse/chi-tiet-phieu-nhap";
    }
}
