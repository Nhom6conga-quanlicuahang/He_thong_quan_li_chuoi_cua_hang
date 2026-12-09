package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.service.PhieuXuatService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse/phieu-xuat")
public class PhieuXuatController {

    private final PhieuXuatService phieuXuatService;

    public PhieuXuatController(
            PhieuXuatService phieuXuatService) {
        this.phieuXuatService = phieuXuatService;
    }

    // Hiển thị danh sách phiếu xuất chờ duyệt
    @GetMapping("/cho-duyet")
    public String danhSachChoDuyet(Model model) {

        model.addAttribute(
                "dsPhieuXuat",
                phieuXuatService.getPhieuXuatChoDuyet()
        );

        return "warehouse/phieu-xuat-cho-duyet";
    }

    // Duyệt phiếu xuất
    @PostMapping("/duyet/{maPhieuXuat}")
    public String duyetPhieuXuat(
            @PathVariable Long maPhieuXuat,
            RedirectAttributes redirectAttributes) {

        try {
            phieuXuatService.duyetPhieuXuat(maPhieuXuat);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Duyệt phiếu xuất thành công!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse/phieu-xuat/cho-duyet";
    }

    // Từ chối phiếu xuất
    @PostMapping("/tu-choi/{maPhieuXuat}")
    public String tuChoiPhieuXuat(
            @PathVariable Long maPhieuXuat,
            RedirectAttributes redirectAttributes) {

        try {
            phieuXuatService.tuChoiPhieuXuat(maPhieuXuat);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã từ chối phiếu xuất!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse/phieu-xuat/cho-duyet";
    }

    // Xem chi tiết phiếu xuất
    @GetMapping("/chi-tiet/{maPhieuXuat}")
    public String xemChiTiet(
            @PathVariable Long maPhieuXuat,
            Model model) {

        model.addAttribute(
                "thongTinPhieu",
                phieuXuatService.getThongTinPhieuXuat(maPhieuXuat)
        );

        model.addAttribute(
                "dsChiTiet",
                phieuXuatService.getChiTietPhieuXuat(maPhieuXuat)
        );

        return "warehouse/chi-tiet-phieu-xuat";
    }
}
