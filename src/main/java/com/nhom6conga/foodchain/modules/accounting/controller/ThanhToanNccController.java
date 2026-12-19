package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;
import com.nhom6conga.foodchain.modules.accounting.service.ThanhToanNccService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/thanh-toan-ncc")
public class ThanhToanNccController {

    private final ThanhToanNccService thanhToanNccService;

    public ThanhToanNccController(
            ThanhToanNccService thanhToanNccService) {

        this.thanhToanNccService = thanhToanNccService;
    }

    // Hiển thị danh sách thanh toán
    @GetMapping
    public String hienThiDanhSach(Model model) {

        model.addAttribute(
                "danhSachThanhToan",
                thanhToanNccService.layTatCaThanhToan());

        return "accounting/thanh-toan-ncc";
    }

    // Hiển thị form thêm thanh toán
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {

        model.addAttribute(
                "thanhToanNcc",
                new ThanhToanNcc());

        return "accounting/thanh-toan-ncc-form";
    }

    // Lập thanh toán
    @PostMapping("/them")
    public String themThanhToan(
            @ModelAttribute("thanhToanNcc") ThanhToanNcc thanhToanNcc,
            RedirectAttributes redirectAttributes) {

        try {

            thanhToanNccService.themThanhToan(thanhToanNcc);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Lập thanh toán thành công. Giao dịch đang chờ xác nhận!");

            return "redirect:/accounting/thanh-toan-ncc";

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());

            return "redirect:/accounting/thanh-toan-ncc/them";
        }
    }

    // Xác nhận thanh toán
    @PostMapping("/xac-nhan/{id}")
    public String xacNhanThanhToan(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            thanhToanNccService.xacNhanThanhToan(id);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã xác nhận thanh toán và cập nhật công nợ!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/thanh-toan-ncc";
    }

    // Đánh dấu thanh toán thất bại
    @PostMapping("/that-bai/{id}")
    public String danhDauThatBai(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            thanhToanNccService.danhDauThatBai(id);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã đánh dấu giao dịch thanh toán thất bại!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/thanh-toan-ncc";
    }
}