package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.admin.service.TaiKhoanAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import jakarta.persistence.EntityNotFoundException;

@Controller
@RequestMapping("/admin/accounts")
public class AccountAdminController {

    private final TaiKhoanRepository taiKhoanRepository;
    private final TaiKhoanAdminService taiKhoanAdminService;
    private final VaiTroRepository vaiTroRepository;

    public AccountAdminController(
            TaiKhoanRepository taiKhoanRepository,
            TaiKhoanAdminService taiKhoanAdminService,
            VaiTroRepository vaiTroRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.taiKhoanAdminService = taiKhoanAdminService;
        this.vaiTroRepository = vaiTroRepository;
    }

    @GetMapping
    public String listAccounts(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("accounts", taiKhoanRepository.findAll());
        return "admin/accounts";
    }

    @PostMapping("/{id}/status")
    public String toggleStatus(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        taiKhoanAdminService.toggleTrangThai(id);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã cập nhật trạng thái tài khoản.");
        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/reset-password")
    public String resetPassword(
            @PathVariable Long id,
            @RequestParam String matKhauMoi,
            @RequestParam String xacNhanMatKhau,
            RedirectAttributes redirectAttributes) {

        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Mật khẩu xác nhận không khớp.");
            return "redirect:/admin/accounts";
        }

        try {
            taiKhoanAdminService.resetMatKhau(id, matKhauMoi);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã đặt lại mật khẩu.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/accounts";
    }

    @GetMapping("/new")
public String showCreateForm() {
    return "admin/account-form";
}

@PostMapping
public String createAccount(
        @RequestParam String tenDangNhap,
        @RequestParam String matKhau,
        @RequestParam(required = false) Long maNhanVien,
        @RequestParam(required = false) Long maKhachHang,
        RedirectAttributes redirectAttributes) {

    try {
        taiKhoanAdminService.taoTaiKhoan(
                tenDangNhap, matKhau, maNhanVien, maKhachHang);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã tạo tài khoản. Tài khoản đang chờ kích hoạt.");
        return "redirect:/admin/accounts";
    } catch (IllegalArgumentException e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/admin/accounts/new";
     }
}
@GetMapping("/{id}/role")
public String showRoleForm(@PathVariable Long id, Model model) {
    var account = taiKhoanRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy tài khoản"));

    model.addAttribute("account", account);
    model.addAttribute(
            "roles",
            vaiTroRepository.findByTrangThaiOrderByTenVaiTroAsc("HOAT_DONG"));

    return "admin/account-role-form";
}

@PostMapping("/{id}/role")
public String assignRole(
        @PathVariable Long id,
        @RequestParam Long maVaiTro,
        @RequestParam String phamViLoai,
        @RequestParam Long maPhamVi,
        RedirectAttributes redirectAttributes) {

    try {
        taiKhoanAdminService.ganVaiTroVaKichHoat(
                id, maVaiTro, phamViLoai, maPhamVi);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã gán vai trò và kích hoạt tài khoản.");
    } catch (IllegalArgumentException | IllegalStateException e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
    }

    return "redirect:/admin/accounts";
    }
}