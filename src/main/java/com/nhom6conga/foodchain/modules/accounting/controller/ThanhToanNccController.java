package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;
import com.nhom6conga.foodchain.modules.accounting.service.ThanhToanNccService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/thanh-toan-ncc")
public class ThanhToanNccController {

    private final ThanhToanNccService thanhToanNccService;

    public ThanhToanNccController(ThanhToanNccService thanhToanNccService) {
        this.thanhToanNccService = thanhToanNccService;
    }

    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachThanhToan",
                thanhToanNccService.layTatCaThanhToan());
        return "accounting/thanh-toan-ncc";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("thanhToanNcc", new ThanhToanNcc());
        return "accounting/thanh-toan-ncc-form";
    }

    @PostMapping("/them")
    public String themThanhToan(
            @ModelAttribute("thanhToanNcc") ThanhToanNcc thanhToanNcc,
            RedirectAttributes redirectAttributes) {

        thanhToanNccService.themThanhToan(thanhToanNcc);

        redirectAttributes.addFlashAttribute(
                "thongBao", "Thêm thanh toán nhà cung cấp thành công!");

        return "redirect:/accounting/thanh-toan-ncc";
    }
}