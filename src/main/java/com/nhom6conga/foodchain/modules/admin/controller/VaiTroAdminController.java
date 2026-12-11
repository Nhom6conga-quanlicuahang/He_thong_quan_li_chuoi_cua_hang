package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.repository.QuyenRepository;
import com.nhom6conga.foodchain.modules.admin.service.VaiTroAdminService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/roles")
public class VaiTroAdminController {

    private final VaiTroRepository vaiTroRepository;
    private final QuyenRepository quyenRepository;
    private final VaiTroAdminService vaiTroAdminService;

    public VaiTroAdminController(
            VaiTroRepository vaiTroRepository,
            QuyenRepository quyenRepository,
            VaiTroAdminService vaiTroAdminService) {
        this.vaiTroRepository = vaiTroRepository;
        this.quyenRepository = quyenRepository;
        this.vaiTroAdminService = vaiTroAdminService;
    }

    @GetMapping
    public String listRoles(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", vaiTroRepository.findRolePermissionOverview());
        return "admin/roles";
    }

    @PostMapping
    public String createRole(
            @RequestParam String maVaiTroCode,
            @RequestParam String tenVaiTro,
            @RequestParam(required = false) String moTa,
            RedirectAttributes redirectAttributes) {
        try {
            vaiTroAdminService.taoVaiTro(maVaiTroCode, tenVaiTro, moTa);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã tạo vai trò mới.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/roles";
    }

    @PostMapping("/{id}/status")
    public String toggleRoleStatus(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            vaiTroAdminService.doiTrangThai(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật trạng thái vai trò.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/roles";
    }

    @GetMapping("/{id}/permissions")
    public String editPermissions(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            var role = vaiTroRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy vai trò."));
            model.addAttribute("role", role);
            model.addAttribute("permissions", quyenRepository.findAllByOrderByNhomQuyenAscTenQuyenAsc());
            model.addAttribute("selectedPermissionIds", vaiTroAdminService.findPermissionIds(id));
            return "admin/role-permissions";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/roles";
        }
    }

    @PostMapping("/{id}/permissions")
    public String updatePermissions(
            @PathVariable Long id,
            @RequestParam(required = false) List<Long> maQuyen,
            RedirectAttributes redirectAttributes) {
        try {
            vaiTroAdminService.capNhatQuyen(id, maQuyen);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật quyền cho vai trò.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/roles";
    }
}
