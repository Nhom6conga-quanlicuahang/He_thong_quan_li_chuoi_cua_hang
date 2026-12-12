package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.service.NhatKyHoatDongAdminService;
import com.nhom6conga.foodchain.modules.admin.service.TaiKhoanAdminService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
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
@RequestMapping("/admin/accounts")
public class AccountAdminController {

    private static final Logger logger =
            LoggerFactory.getLogger(AccountAdminController.class);

    private final TaiKhoanRepository taiKhoanRepository;
    private final TaiKhoanAdminService taiKhoanAdminService;
    private final VaiTroRepository vaiTroRepository;
    private final NhatKyHoatDongAdminService nhatKyService;

    public AccountAdminController(
            TaiKhoanRepository taiKhoanRepository,
            TaiKhoanAdminService taiKhoanAdminService,
            VaiTroRepository vaiTroRepository,
            NhatKyHoatDongAdminService nhatKyService) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.taiKhoanAdminService = taiKhoanAdminService;
        this.vaiTroRepository = vaiTroRepository;
        this.nhatKyService = nhatKyService;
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
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            var taiKhoan = taiKhoanRepository.findById(id)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Không tìm thấy tài khoản"));

            String trangThaiCu = taiKhoan.getTrangThai();
            String trangThaiMoi = taiKhoanAdminService.toggleTrangThai(id);

            nhatKyService.ghiNhanThayDoiTrangThaiTaiKhoan(
                    authentication.getName(),
                    id,
                    trangThaiCu,
                    trangThaiMoi,
                    request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật trạng thái tài khoản.");
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/reset-password")
    public String resetPassword(
            @PathVariable Long id,
            @RequestParam String matKhauMoi,
            @RequestParam String xacNhanMatKhau,
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Mật khẩu xác nhận không khớp.");
            return "redirect:/admin/accounts";
        }

        try {
            taiKhoanAdminService.resetMatKhau(id, matKhauMoi);
            nhatKyService.ghiNhanHanhDong(
                    authentication.getName(),
                    "DAT_LAI_MAT_KHAU",
                    "TAI_KHOAN",
                    id,
                    "{}",
                    request.getRemoteAddr());
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã đặt lại mật khẩu.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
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
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            taiKhoanAdminService.taoTaiKhoan(
                    tenDangNhap,
                    matKhau,
                    maNhanVien,
                    maKhachHang,
                    authentication.getName(),
                    request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo tài khoản. Tài khoản đang chờ kích hoạt.");
            return "redirect:/admin/accounts";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/accounts/new";
        } catch (DataIntegrityViolationException e) {
            logger.error("Không thể tạo tài khoản do vi phạm ràng buộc dữ liệu.", e);
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Dữ liệu không đáp ứng ràng buộc. Xem lỗi chi tiết ở terminal backend.");
            return "redirect:/admin/accounts/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {
        var account = taiKhoanRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản."));

        model.addAttribute("account", account);
        return "admin/account-edit";
    }

    @PostMapping("/{id}/edit")
    public String updateAccount(
            @PathVariable Long id,
            @RequestParam String tenDangNhap,
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            taiKhoanAdminService.capNhatTenDangNhap(id, tenDangNhap);

            nhatKyService.ghiNhanHanhDong(
                    authentication.getName(),
                    "CAP_NHAT_TEN_DANG_NHAP",
                    "TAI_KHOAN",
                    id,
                    "{}",
                    request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Đã cập nhật tên đăng nhập.");
            return "redirect:/admin/accounts";
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/accounts/" + id + "/edit";
        }
    }

    @GetMapping("/{id}/role")
    public String showRoleForm(
            @PathVariable Long id,
            Model model) {
        var account = taiKhoanRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản"));

        model.addAttribute("account", account);
        model.addAttribute(
                "roles",
                vaiTroRepository.findByTrangThaiOrderByTenVaiTroAsc("HOAT_DONG"));
        model.addAttribute(
                "vaiTroDaGan",
                taiKhoanAdminService.layVaiTroCuaTaiKhoan(id));

        return "admin/account-role-form";
    }

    @PostMapping("/{id}/role")
    public String assignRole(
            @PathVariable Long id,
            @RequestParam Long maVaiTro,
            @RequestParam String phamViLoai,
            @RequestParam Long maPhamVi,
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            var taiKhoan = taiKhoanRepository.findById(id)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Không tìm thấy tài khoản"));

            String thongBao;
            if ("CHO_KICH_HOAT".equals(taiKhoan.getTrangThai())) {
                taiKhoanAdminService.ganVaiTroVaKichHoat(
                        id, maVaiTro, phamViLoai, maPhamVi);
                thongBao = "Đã gán vai trò và kích hoạt tài khoản.";
            } else {
                taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(
                        id, maVaiTro, phamViLoai, maPhamVi);
                thongBao = "Đã thêm vai trò cho tài khoản.";
            }

            String duLieuSau = "{\"ma_vai_tro\":" + maVaiTro
                    + ",\"pham_vi_loai\":\"" + phamViLoai
                    + "\",\"ma_pham_vi\":" + maPhamVi + "}";

            nhatKyService.ghiNhanHanhDong(
                    authentication.getName(),
                    "GAN_VAI_TRO",
                    "TAI_KHOAN",
                    id,
                    duLieuSau,
                    request.getRemoteAddr());

            redirectAttributes.addFlashAttribute("successMessage", thongBao);
        } catch (IllegalArgumentException
                 | IllegalStateException
                 | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/accounts/" + id + "/role";
        }

        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/role/{maGanVaiTro}/delete")
    public String removeRole(
            @PathVariable Long id,
            @PathVariable Long maGanVaiTro,
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            taiKhoanAdminService.goVaiTro(id, maGanVaiTro);

            nhatKyService.ghiNhanHanhDong(
                    authentication.getName(),
                    "GO_VAI_TRO",
                    "TAI_KHOAN",
                    id,
                    "{\"ma_gan_vai_tro\":" + maGanVaiTro + "}",
                    request.getRemoteAddr());

            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ vai trò.");
        } catch (IllegalArgumentException
                 | IllegalStateException
                 | EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/accounts/" + id + "/role";
    }
}