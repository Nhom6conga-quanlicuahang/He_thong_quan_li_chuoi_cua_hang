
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

    // Hiển thị danh sách phiếu chi
    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachPhieuChi",
                phieuChiService.layTatCaPhieuChi());

        return "accounting/phieu-chi";
    }

    // Hiển thị form thêm
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("phieuChi", new PhieuChi());
        model.addAttribute("cheDoSua", false);

        return "accounting/phieu-chi-form";
    }

    // Xử lý thêm phiếu chi
    @PostMapping("/them")
    public String themPhieuChi(
            @ModelAttribute("phieuChi") PhieuChi phieuChi,
            RedirectAttributes redirectAttributes) {

        try {
            phieuChiService.themPhieuChi(phieuChi);

            redirectAttributes.addFlashAttribute(
                    "thongBao", "Thêm phiếu chi thành công!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "loi", e.getMessage());
        }

        return "redirect:/accounting/phieu-chi";
    }

    // Hiển thị form sửa
    @GetMapping("/sua/{id}")
    public String hienThiFormSua(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            PhieuChi phieuChi = phieuChiService
                    .timPhieuChiTheoMa(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Không tìm thấy phiếu chi!"));

            if (!"CHO_DUYET".equals(phieuChi.getTrangThai())) {
                redirectAttributes.addFlashAttribute(
                        "loi", "Chỉ được sửa phiếu chi đang chờ duyệt!");

                return "redirect:/accounting/phieu-chi";
            }

            model.addAttribute("phieuChi", phieuChi);
            model.addAttribute("cheDoSua", true);

            return "accounting/phieu-chi-form";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "loi", e.getMessage());

            return "redirect:/accounting/phieu-chi";
        }
    }

    // Xử lý cập nhật phiếu chi
    @PostMapping("/sua/{id}")
    public String suaPhieuChi(
            @PathVariable Long id,
            @ModelAttribute("phieuChi") PhieuChi phieuChi,
            RedirectAttributes redirectAttributes) {

        try {
            phieuChiService.suaPhieuChi(id, phieuChi);

            redirectAttributes.addFlashAttribute(
                    "thongBao", "Cập nhật phiếu chi thành công!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "loi", e.getMessage());
        }

        return "redirect:/accounting/phieu-chi";
    }

    // Hủy phiếu chi
    @PostMapping("/huy/{id}")
    public String huyPhieuChi(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            phieuChiService.huyPhieuChi(id);

            redirectAttributes.addFlashAttribute(
                    "thongBao", "Hủy phiếu chi thành công!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "loi", e.getMessage());
        }

        return "redirect:/accounting/phieu-chi";
    }
}
