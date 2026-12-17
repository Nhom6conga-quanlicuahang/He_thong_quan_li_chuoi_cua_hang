package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainPriceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain/prices")
public class ChainPriceController {

    private final ChainPriceService service;

    public ChainPriceController(ChainPriceService service) {
        this.service = service;
    }

    @GetMapping
    public String index(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(defaultValue = "") String trangThai,
            @RequestParam(required = false) Long maDanhMuc,
            @RequestParam(defaultValue = "") String nguoiTao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            Principal principal,
            Model model) {

        model.addAttribute("currentPage", "prices");
        model.addAttribute("pageTitle", "Quản lý giá bán");
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("maDanhMuc", maDanhMuc);
        model.addAttribute("nguoiTao", nguoiTao);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        try {
            LocalDateTime from = tuNgay == null ? null : tuNgay.atStartOfDay();
            LocalDateTime to = denNgay == null ? null : denNgay.plusDays(1).atStartOfDay();

            List<Map<String, Object>> rows = service.prices(
                    principal.getName(), tuKhoa, trangThai, maDanhMuc, nguoiTao, from, to);

            model.addAttribute("priceList", rows);
            model.addAttribute("tongDeXuat", rows.size());
            model.addAttribute("choDuyet", rows.stream()
                    .filter(row -> "CHO_DUYET".equals(row.get("trangThai"))).count());
            model.addAttribute("daDuyet", rows.stream()
                    .filter(row -> "DA_DUYET".equals(row.get("trangThai"))).count());
            model.addAttribute("tuChoi", rows.stream()
                    .filter(row -> "TU_CHOI".equals(row.get("trangThai"))).count());
            model.addAttribute("priceProductList", service.products(principal.getName()));
            model.addAttribute("priceCategoryList", service.categories(principal.getName()));
        } catch (AccessDeniedException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            addEmptyData(model);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Không thể tải dữ liệu giá bán: " + ex.getMessage());
            addEmptyData(model);
        }

        return "chain/prices";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam Long maSanPham,
            @RequestParam String giaMoi,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hieuLucTu,
            @RequestParam String lyDo,
            Principal principal,
            RedirectAttributes redirect) {
        try {
            BigDecimal parsedPrice = parseVnd(giaMoi);
            service.create(principal.getName(), maSanPham, parsedPrice, hieuLucTu, lyDo);
            redirect.addFlashAttribute("successMessage",
                    "Tạo đề xuất thay đổi giá thành công. Đề xuất đang chờ phê duyệt.");
        } catch (Exception ex) {
            redirect.addFlashAttribute("errorMessage", "Không thể tạo đề xuất: " + ex.getMessage());
        }
        return "redirect:/chain/prices";
    }

    @PostMapping("/{id}/approve")
    public String approve(
            @PathVariable long id,
            Principal principal,
            RedirectAttributes redirect) {
        try {
            service.approve(principal.getName(), id);
            redirect.addFlashAttribute("successMessage", "Phê duyệt đề xuất thay đổi giá thành công.");
        } catch (Exception ex) {
            redirect.addFlashAttribute("errorMessage", "Không thể phê duyệt đề xuất: " + ex.getMessage());
        }
        return "redirect:/chain/prices";
    }

    @PostMapping("/{id}/reject")
    public String reject(
            @PathVariable long id,
            Principal principal,
            RedirectAttributes redirect) {
        try {
            service.reject(principal.getName(), id);
            redirect.addFlashAttribute("successMessage", "Đã từ chối đề xuất thay đổi giá.");
        } catch (Exception ex) {
            redirect.addFlashAttribute("errorMessage", "Không thể từ chối đề xuất: " + ex.getMessage());
        }
        return "redirect:/chain/prices";
    }

    /** Chấp nhận dạng 1234567, 1.234.567 hoặc 1,234,567; không chấp nhận số thập phân. */
    private BigDecimal parseVnd(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập giá bán mới.");
        }

        String normalized = rawValue.trim().replace(".", "").replace(",", "").replace(" ", "");
        if (!normalized.matches("[0-9]{1,12}")) {
            throw new IllegalArgumentException("Giá bán phải là số nguyên dương, tối đa 12 chữ số.");
        }

        BigDecimal value = new BigDecimal(normalized);
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá bán phải lớn hơn 0.");
        }
        return value;
    }

    private void addEmptyData(Model model) {
        model.addAttribute("priceList", List.of());
        model.addAttribute("priceProductList", List.of());
        model.addAttribute("priceCategoryList", List.of());
        model.addAttribute("tongDeXuat", 0);
        model.addAttribute("choDuyet", 0);
        model.addAttribute("daDuyet", 0);
        model.addAttribute("tuChoi", 0);
    }
}
