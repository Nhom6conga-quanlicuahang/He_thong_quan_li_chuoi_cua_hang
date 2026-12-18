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
        return "accounting/phieu-thu";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("phieuThu", new PhieuThu());
        return "accounting/phieu-thu-form";
    }

    @PostMapping("/them")
    public String themPhieuThu(
            @ModelAttribute("phieuThu") PhieuThu phieuThu,
            RedirectAttributes redirectAttributes) {

        phieuThuService.themPhieuThu(phieuThu);

        redirectAttributes.addFlashAttribute(
                "thongBao", "Thêm phiếu thu thành công!");

        return "redirect:/accounting/phieu-thu";
    }
}