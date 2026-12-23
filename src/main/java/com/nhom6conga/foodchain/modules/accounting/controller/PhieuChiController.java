package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import com.nhom6conga.foodchain.modules.accounting.service.PhieuChiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/phieu-chi")
public class PhieuChiController {

    private final PhieuChiService phieuChiService;

    public PhieuChiController(PhieuChiService phieuChiService) {
        this.phieuChiService = phieuChiService;
    }

    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachPhieuChi",
                phieuChiService.layTatCaPhieuChi());
        return "accounting/phieu-chi";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("phieuChi", new PhieuChi());
        return "accounting/phieu-chi-form";
    }

    @PostMapping("/them")
    public String themPhieuChi(
            @ModelAttribute("phieuChi") PhieuChi phieuChi,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            phieuChiService.themPhieuChi(phieuChi);
            redirectAttributes.addFlashAttribute(
                    "thongBao", "Thêm phiếu chi thành công!");
            return "redirect:/accounting/phieu-chi";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
            return "accounting/phieu-chi-form";
        }
    }
}