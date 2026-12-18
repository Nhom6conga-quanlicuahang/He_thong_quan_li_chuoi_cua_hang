package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.DanhMucSanPhamAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.persistence.EntityNotFoundException;

@Controller
@RequestMapping("/admin/categories")
public class DanhMucSanPhamAdminController {

    private final DanhMucSanPhamAdminService danhMucService;

    public DanhMucSanPhamAdminController(
            DanhMucSanPhamAdminService danhMucService) {
        this.danhMucService = danhMucService;
    }

    @GetMapping
    public String danhSach(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("danhMucs", danhMucService.layDanhSach());
        return "admin/danh-muc";
    }

    @PostMapping
    public String tao(
            @RequestParam String maCode,
            @RequestParam String tenDanhMuc,
            @RequestParam(required = false) String moTa,
            @RequestParam(required = false) Long maDanhMucCha,
            RedirectAttributes redirectAttributes) {
        try {
            danhMucService.taoDanhMuc(
                    maCode, tenDanhMuc, moTa, maDanhMucCha);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã thêm danh mục sản phẩm.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/status")
    public String doiTrangThai(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        danhMucService.doiTrangThai(id);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật trạng thái danh mục.");
        return "redirect:/admin/categories";
    }
    @GetMapping("/{id}/edit")
public String hienThiFormSua(@PathVariable Long id, Model model) {
    model.addAttribute("danhMuc", danhMucService.layTheoId(id));
    model.addAttribute("danhMucs", danhMucService.layDanhSach());
    return "admin/danh-muc-edit";
}

@PostMapping("/{id}/edit")
public String capNhat(
        @PathVariable Long id,
        @RequestParam String maCode,
        @RequestParam String tenDanhMuc,
        @RequestParam(required = false) String moTa,
        @RequestParam(required = false) Long maDanhMucCha,
        RedirectAttributes redirectAttributes) {
    try {
        danhMucService.capNhatDanhMuc(
                id, maCode, tenDanhMuc, moTa, maDanhMucCha);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật danh mục.");
    } catch (IllegalArgumentException | EntityNotFoundException e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/admin/categories/" + id + "/edit";
    }

    return "redirect:/admin/categories";
    }
}