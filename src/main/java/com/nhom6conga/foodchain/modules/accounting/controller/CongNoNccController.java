package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import com.nhom6conga.foodchain.modules.accounting.service.CongNoNccService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/cong-no-ncc")
public class CongNoNccController {

    private final CongNoNccService congNoNccService;

    public CongNoNccController(CongNoNccService congNoNccService) {
        this.congNoNccService = congNoNccService;
    }

    // Hiển thị danh sách công nợ
    @GetMapping
    public String hienThiDanhSach(Model model) {

        model.addAttribute(
                "danhSachCongNo",
                congNoNccService.layTatCaCongNo());

        return "accounting/cong-no-ncc";
    }

    // Hiển thị form thêm công nợ
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {

        model.addAttribute("congNo", new CongNoNcc());

        return "accounting/cong-no-ncc-form";
    }

    // Thêm công nợ
    @PostMapping("/them")
    public String themCongNo(
            @ModelAttribute("congNo") CongNoNcc congNo,
            RedirectAttributes redirectAttributes) {

        try {

            congNoNccService.themCongNo(congNo);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Thêm công nợ thành công!");

            return "redirect:/accounting/cong-no-ncc";

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());

            return "redirect:/accounting/cong-no-ncc/them";
        }
    }
}