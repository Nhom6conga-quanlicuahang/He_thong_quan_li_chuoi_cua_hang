package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import com.nhom6conga.foodchain.modules.accounting.service.PhieuThuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/phieu-thu")
public class PhieuThuController {

    private final PhieuThuService phieuThuService;

    public PhieuThuController(PhieuThuService phieuThuService) {
        this.phieuThuService = phieuThuService;
    }

    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachPhieuThu",
                phieuThuService.layTatCaPhieuThu());
        model.addAttribute("lichSuChuyenKhoan",
                phieuThuService.layLichSuChuyenKhoan());
        return "accounting/phieu-thu";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("phieuThu", new PhieuThu());
        model.addAttribute("isEditing", false);
        model.addAttribute("formAction", "/accounting/phieu-thu/them");
        return "accounting/phieu-thu-form";
    }

    @GetMapping("/{maPhieuThu}/sua")
    public String hienThiFormSua(@PathVariable Long maPhieuThu, Model model,
                                 RedirectAttributes redirectAttributes) {
        return phieuThuService.timPhieuThuTheoMa(maPhieuThu).map(phieuThu -> {
            model.addAttribute("phieuThu", phieuThu);
            model.addAttribute("isEditing", true);
            model.addAttribute("formAction", "/accounting/phieu-thu/" + maPhieuThu + "/sua");
            return "accounting/phieu-thu-form";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("loi", "Không tìm thấy phiếu thu cần sửa.");
            return "redirect:/accounting/phieu-thu";
        });
    }

    @PostMapping("/them")
    public String themPhieuThu(
            @ModelAttribute("phieuThu") PhieuThu phieuThu,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            phieuThuService.themPhieuThu(phieuThu);
            redirectAttributes.addFlashAttribute(
                    "thongBao", "Thêm phiếu thu thành công!");
            return "redirect:/accounting/phieu-thu";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
            model.addAttribute("isEditing", false);
            model.addAttribute("formAction", "/accounting/phieu-thu/them");
            return "accounting/phieu-thu-form";
        }
    }

    @PostMapping("/{maPhieuThu}/sua")
    public String capNhatPhieuThu(
            @PathVariable Long maPhieuThu,
            @ModelAttribute("phieuThu") PhieuThu phieuThu,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            phieuThuService.capNhatPhieuThu(maPhieuThu, phieuThu);
            redirectAttributes.addFlashAttribute("thongBao", "Cập nhật phiếu thu thành công!");
            return "redirect:/accounting/phieu-thu";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
            model.addAttribute("isEditing", true);
            model.addAttribute("formAction", "/accounting/phieu-thu/" + maPhieuThu + "/sua");
            return "accounting/phieu-thu-form";
        }
    }
}
