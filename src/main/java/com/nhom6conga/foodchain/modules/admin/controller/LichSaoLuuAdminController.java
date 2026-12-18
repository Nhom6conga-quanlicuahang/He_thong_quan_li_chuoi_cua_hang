package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.LichSaoLuuAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/backups")
public class LichSaoLuuAdminController {

    private final LichSaoLuuAdminService lichSaoLuuService;

    public LichSaoLuuAdminController(
            LichSaoLuuAdminService lichSaoLuuService) {
        this.lichSaoLuuService = lichSaoLuuService;
    }

    @GetMapping
    public String hienThiLichSu(
            Authentication authentication,
            Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute(
                "lichSuSaoLuu",
                lichSaoLuuService.layLichSuMoiNhat());
        return "admin/lich-su-sao-luu";
    }

    @PostMapping("/create")
    public String taoBanSaoLuu(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            lichSaoLuuService.taoBanSaoLuu(authentication.getName());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã tạo bản sao lưu.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/backups";
    }
    @PostMapping("/{id}/restore")
public String phucHoi(
        @PathVariable Long id,
        Authentication authentication,
        RedirectAttributes redirectAttributes) {
    try {
        lichSaoLuuService.phucHoiBanSaoLuu(id, authentication.getName());
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã phục hồi dữ liệu từ bản sao lưu.");
    } catch (IllegalArgumentException | IllegalStateException e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage", e.getMessage());
    }

    return "redirect:/admin/backups";
    }
}