package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.DonViTinhAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/units")
public class DonViTinhAdminController {

    private final DonViTinhAdminService donViTinhAdminService;

    public DonViTinhAdminController(
            DonViTinhAdminService donViTinhAdminService) {
        this.donViTinhAdminService = donViTinhAdminService;
    }

    @GetMapping
    public String danhSach(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("donViTinhs", donViTinhAdminService.layDanhSach());
        return "admin/don-vi-tinh";
    }

    @PostMapping
    public String tao(
            @RequestParam String maCode,
            @RequestParam String tenDonVi,
            @RequestParam(required = false) String moTa,
            RedirectAttributes redirectAttributes) {
        try {
            donViTinhAdminService.taoDonViTinh(maCode, tenDonVi, moTa);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã thêm đơn vị tính.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/units";
    }

    @PostMapping("/{id}/status")
    public String doiTrangThai(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        donViTinhAdminService.doiTrangThai(id);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật trạng thái đơn vị tính.");
        return "redirect:/admin/units";
    }
    @GetMapping("/{id}/edit")
public String hienThiFormSua(@PathVariable Long id, Model model) {
    model.addAttribute("donViTinh", donViTinhAdminService.layTheoId(id));
    return "admin/don-vi-tinh-edit";
}

@PostMapping("/{id}/edit")
public String capNhat(
        @PathVariable Long id,
        @RequestParam String maCode,
        @RequestParam String tenDonVi,
        @RequestParam(required = false) String moTa,
        RedirectAttributes redirectAttributes) {
    try {
        donViTinhAdminService.capNhatDonViTinh(
                id, maCode, tenDonVi, moTa);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật đơn vị tính.");
    } catch (IllegalArgumentException | EntityNotFoundException e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/admin/units/" + id + "/edit";
    }

    return "redirect:/admin/units";
    }
}