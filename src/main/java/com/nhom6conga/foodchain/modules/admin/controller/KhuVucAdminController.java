package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.KhuVucAdminService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/areas")
public class KhuVucAdminController {

    private final KhuVucAdminService khuVucService;

    public KhuVucAdminController(KhuVucAdminService khuVucService) {
        this.khuVucService = khuVucService;
    }

    @GetMapping
    public String danhSach(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("khuVucs", khuVucService.layDanhSach());
        return "admin/khu-vuc";
    }

    @PostMapping
    public String tao(
            @RequestParam String tenKhuVuc,
            @RequestParam(required = false) String moTa,
            RedirectAttributes redirectAttributes) {
        try {
            khuVucService.taoKhuVuc(tenKhuVuc, moTa);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã thêm khu vực.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/areas";
    }

    @PostMapping("/{id}/status")
    public String doiTrangThai(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            khuVucService.doiTrangThai(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật trạng thái khu vực.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/areas";
    }
    @GetMapping("/{id}/edit")
public String hienThiFormSua(@PathVariable Long id, Model model) {
    model.addAttribute("khuVuc", khuVucService.layTheoId(id));
    return "admin/khu-vuc-edit";
}

@PostMapping("/{id}/edit")
public String capNhat(
        @PathVariable Long id,
        @RequestParam String tenKhuVuc,
        @RequestParam(required = false) String moTa,
        RedirectAttributes redirectAttributes) {
    try {
        khuVucService.capNhatKhuVuc(id, tenKhuVuc, moTa);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật khu vực.");
    } catch (IllegalArgumentException | EntityNotFoundException e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage", e.getMessage());
        return "redirect:/admin/areas/" + id + "/edit";
    }

    return "redirect:/admin/areas";
    }
}