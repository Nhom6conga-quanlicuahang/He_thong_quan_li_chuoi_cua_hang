package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.KhuVucAdminService;
import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import com.nhom6conga.foodchain.modules.store.service.CuaHangService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/stores")
public class CuaHangAdminController {

    private final CuaHangService cuaHangService;
    private final KhuVucAdminService khuVucAdminService;

    public CuaHangAdminController(
            CuaHangService cuaHangService,
            KhuVucAdminService khuVucAdminService) {
        this.cuaHangService = cuaHangService;
        this.khuVucAdminService = khuVucAdminService;
    }

    @GetMapping
    public String danhSach(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("cuaHangs", cuaHangService.layDanhSach());
        return "admin/cua-hang";
    }

    @GetMapping("/new")
    public String hienThiForm(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("cuaHang", new CuaHang());
        model.addAttribute("khuVucs", khuVucAdminService.layDanhSach());
        return "admin/cua-hang-form";
    }

    @PostMapping
    public String tao(
            @ModelAttribute("cuaHang") CuaHang cuaHang,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            cuaHangService.taoCuaHang(cuaHang);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã thêm cửa hàng.");
            return "redirect:/admin/stores";
        } catch (IllegalArgumentException e) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("khuVucs", khuVucAdminService.layDanhSach());
            return "admin/cua-hang-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String hienThiFormSua(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("id", id);
        model.addAttribute("cuaHang", cuaHangService.layTheoId(id));
        model.addAttribute("khuVucs", khuVucAdminService.layDanhSach());
        return "admin/cua-hang-edit";
    }

    @PostMapping("/{id}/edit")
    public String capNhat(
            @PathVariable Long id,
            @ModelAttribute("cuaHang") CuaHang cuaHang,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            cuaHangService.capNhatCuaHang(id, cuaHang);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật cửa hàng.");
            return "redirect:/admin/stores";
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("id", id);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("khuVucs", khuVucAdminService.layDanhSach());
            return "admin/cua-hang-edit";
        }
    }
}
