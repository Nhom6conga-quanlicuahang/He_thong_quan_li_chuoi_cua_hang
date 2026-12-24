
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

    // Hiển thị danh sách
    @GetMapping
    public String hienThiDanhSach(Model model) {

        model.addAttribute(
                "danhSachPhieuThu",
                phieuThuService.layTatCaPhieuThu()
        );

        return "accounting/phieu-thu";
    }

    // Hiển thị form thêm
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {

        model.addAttribute("phieuThu", new PhieuThu());
        model.addAttribute("cheDoSua", false);
        model.addAttribute("urlLuu", "/accounting/phieu-thu/them");

        return "accounting/phieu-thu-form";
    }

    // Xử lý thêm
    @PostMapping("/them")
    public String themPhieuThu(
            @ModelAttribute("phieuThu") PhieuThu phieuThu,
            RedirectAttributes redirectAttributes) {

        try {

            phieuThuService.themPhieuThu(phieuThu);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Thêm phiếu thu thành công!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/accounting/phieu-thu";
    }

    // Hiển thị form sửa
    @GetMapping("/sua/{id}")
    public String hienThiFormSua(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            PhieuThu phieuThu = phieuThuService.layPhieuThuDeSua(id);

            model.addAttribute("phieuThu", phieuThu);
            model.addAttribute("cheDoSua", true);
            model.addAttribute(
                    "urlLuu",
                    "/accounting/phieu-thu/sua/" + id
            );

            return "accounting/phieu-thu-form";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );

            return "redirect:/accounting/phieu-thu";
        }
    }

    // Xử lý sửa
    @PostMapping("/sua/{id}")
    public String suaPhieuThu(
            @PathVariable Long id,
            @ModelAttribute("phieuThu") PhieuThu phieuThu,
            RedirectAttributes redirectAttributes) {

        try {

            phieuThuService.capNhatPhieuThu(id, phieuThu);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Cập nhật phiếu thu thành công!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/accounting/phieu-thu";
    }
}
