package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.ChuoiCuaHangAdminService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/chain")
public class ChuoiCuaHangAdminController {

    private final ChuoiCuaHangAdminService chuoiService;

    public ChuoiCuaHangAdminController(
            ChuoiCuaHangAdminService chuoiService) {
        this.chuoiService = chuoiService;
    }

    @GetMapping
    public String hienThi(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("chuoi", chuoiService.layThongTin());
        return "admin/chuoi-cua-hang";
    }

    @PostMapping
    public String capNhat(
            @RequestParam Long id,
            @RequestParam String tenChuoi,
            @RequestParam(required = false) String maSoThue,
            @RequestParam(required = false) String diaChi,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(required = false) String email,
            RedirectAttributes redirectAttributes) {
        try {
            chuoiService.capNhatThongTin(
                    id, tenChuoi, maSoThue, diaChi, soDienThoai, email);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật thông tin chuỗi.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/chain";
    }
}