package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import com.nhom6conga.foodchain.modules.accounting.service.DeNghiChiPhiService;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/de-nghi-chi-phi")
public class DeNghiChiPhiController {

    private final DeNghiChiPhiService deNghiChiPhiService;
    private final TaiKhoanRepository taiKhoanRepository;

    public DeNghiChiPhiController(
            DeNghiChiPhiService deNghiChiPhiService,
            TaiKhoanRepository taiKhoanRepository) {

        this.deNghiChiPhiService = deNghiChiPhiService;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    // Hiển thị danh sách đề nghị
    @GetMapping
    public String hienThiDanhSach(
            Model model,
            Authentication authentication) {

        model.addAttribute(
                "danhSachDeNghiChiPhi",
                deNghiChiPhiService.layTatCaDeNghiChiPhi());

        model.addAttribute(
                "coQuyenKiemTra",
                coVaiTro(authentication, "ROLE_ACCOUNTANT", "ROLE_SUPER_ADMIN"));

        model.addAttribute(
                "coQuyenDuyet",
                coVaiTro(authentication,
                        "ROLE_STORE_MANAGER",
                        "ROLE_AREA_MANAGER",
                        "ROLE_CHAIN_MANAGER",
                        "ROLE_SUPER_ADMIN"));

        return "accounting/de-nghi-chi-phi";
    }

    // Hiển thị form thêm đề nghị
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {

        model.addAttribute(
                "deNghiChiPhi",
                new DeNghiChiPhi());

        return "accounting/de-nghi-chi-phi-form";
    }

    // Thêm đề nghị
    @PostMapping("/them")
    public String themDeNghiChiPhi(
            @ModelAttribute("deNghiChiPhi") DeNghiChiPhi deNghiChiPhi,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            Long maNguoiDeNghi = layMaTaiKhoan(authentication);

            deNghiChiPhiService.themDeNghiChiPhi(
                    deNghiChiPhi,
                    maNguoiDeNghi);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Thêm đề nghị chi phí thành công! Đang chờ kế toán kiểm tra.");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());

            return "redirect:/accounting/de-nghi-chi-phi/them";
        }

        return "redirect:/accounting/de-nghi-chi-phi";
    }

    // Kế toán chấp nhận kiểm tra
    @PostMapping("/{id}/kiem-tra")
    public String kiemTraDeNghi(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (!coVaiTro(
                    authentication,
                    "ROLE_ACCOUNTANT",
                    "ROLE_SUPER_ADMIN")) {

                throw new IllegalStateException(
                        "Bạn không có quyền kiểm tra đề nghị chi phí!");
            }

            Long maKeToan = layMaTaiKhoan(authentication);

            deNghiChiPhiService.chuyenChoDuyet(id, maKeToan);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã kiểm tra và chuyển đề nghị cho quản lý phê duyệt!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/de-nghi-chi-phi";
    }

    // Kế toán từ chối
    @PostMapping("/{id}/tu-choi-kiem-tra")
    public String tuChoiKiemTra(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (!coVaiTro(
                    authentication,
                    "ROLE_ACCOUNTANT",
                    "ROLE_SUPER_ADMIN")) {

                throw new IllegalStateException(
                        "Bạn không có quyền từ chối đề nghị ở bước kiểm tra!");
            }

            Long maKeToan = layMaTaiKhoan(authentication);

            deNghiChiPhiService.tuChoiKiemTra(id, maKeToan);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã từ chối đề nghị chi phí!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/de-nghi-chi-phi";
    }

    // Quản lý phê duyệt
    @PostMapping("/{id}/duyet")
    public String pheDuyet(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (!coVaiTro(
                    authentication,
                    "ROLE_STORE_MANAGER",
                    "ROLE_AREA_MANAGER",
                    "ROLE_CHAIN_MANAGER",
                    "ROLE_SUPER_ADMIN")) {

                throw new IllegalStateException(
                        "Bạn không có quyền phê duyệt đề nghị chi phí!");
            }

            Long maNguoiDuyet = layMaTaiKhoan(authentication);

            deNghiChiPhiService.pheDuyet(id, maNguoiDuyet);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã phê duyệt đề nghị chi phí!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/de-nghi-chi-phi";
    }

    // Quản lý từ chối
    @PostMapping("/{id}/tu-choi-duyet")
    public String tuChoiDuyet(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (!coVaiTro(
                    authentication,
                    "ROLE_STORE_MANAGER",
                    "ROLE_AREA_MANAGER",
                    "ROLE_CHAIN_MANAGER",
                    "ROLE_SUPER_ADMIN")) {

                throw new IllegalStateException(
                        "Bạn không có quyền từ chối đề nghị ở bước phê duyệt!");
            }

            Long maNguoiDuyet = layMaTaiKhoan(authentication);

            deNghiChiPhiService.tuChoiDuyet(id, maNguoiDuyet);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Đã từ chối đề nghị chi phí!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    ex.getMessage());
        }

        return "redirect:/accounting/de-nghi-chi-phi";
    }

    // Lấy mã tài khoản đang đăng nhập
    private Long layMaTaiKhoan(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new IllegalStateException(
                    "Bạn chưa đăng nhập!");
        }

        return taiKhoanRepository
                .findByTenDangNhap(authentication.getName())
                .map(taiKhoan -> taiKhoan.getMaTaiKhoan())
                .orElseThrow(() -> new IllegalStateException(
                        "Không tìm thấy tài khoản đang đăng nhập!"));
    }

    // Kiểm tra vai trò
    private boolean coVaiTro(
            Authentication authentication,
            String... danhSachVaiTro) {

        if (authentication == null) {
            return false;
        }

        for (String vaiTro : danhSachVaiTro) {

            boolean tonTai = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            vaiTro.equals(authority.getAuthority()));

            if (tonTai) {
                return true;
            }
        }

        return false;
    }
}