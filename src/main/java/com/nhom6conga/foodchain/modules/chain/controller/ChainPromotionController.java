
package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.dto.ChainPromotionForm;
import com.nhom6conga.foodchain.modules.chain.service.ChainPromotionService;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/chain/promotions")
public class ChainPromotionController {

    private final ChainPromotionService promotionService;

    public ChainPromotionController(
            ChainPromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /**
     * Hiển thị danh sách chương trình khuyến mãi.
     */
    @GetMapping
    public String promotionsPage(
            Principal principal,
            Model model,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        String username = principal.getName();

        model.addAttribute("currentPage", "promotions");
        model.addAttribute("pageTitle", "Quản lý khuyến mãi");
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status == null ? "ALL" : status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        if (!model.containsAttribute("promotionForm")) {
            model.addAttribute("promotionForm", new ChainPromotionForm());
        }

        try {
            model.addAttribute(
                    "promotionList",
                    promotionService.searchPromotions(
                            username, keyword, status,
                            fromDate == null ? null : fromDate.atStartOfDay(),
                            toDate == null ? null : toDate.plusDays(1).atStartOfDay().minusNanos(1)
                    )
            );

            model.addAttribute(
                    "productList",
                    promotionService.activeProducts(username)
            );

        } catch (AccessDeniedException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("promotionList", List.of());
            model.addAttribute("productList", List.of());

        } catch (Exception ex) {
            model.addAttribute(
                    "errorMessage",
                    "Không thể tải dữ liệu khuyến mãi: " + ex.getMessage()
            );
            model.addAttribute("promotionList", List.of());
            model.addAttribute("productList", List.of());
        }

        return "chain/promotions";
    }

    /**
     * Tạo chương trình khuyến mãi.
     */
    @PostMapping("/create")
    public String create(
            @ModelAttribute ChainPromotionForm form,
            @RequestParam(defaultValue = "NHAP") String action,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            long id = promotionService.create(
                    principal.getName(),
                    form,
                    action
            );

            String code = form.getMaKhuyenMaiCode()
                    .trim()
                    .toUpperCase();

            String message = "Đã tạo chương trình " + code;

            if ("CHO_DUYET".equals(action)) {
                message += " và gửi duyệt.";
            } else {
                message += " dưới dạng bản nháp.";
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    message + " (Mã bản ghi: " + id + ")"
            );

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "promotionForm",
                    form
            );
        }

        return "redirect:/chain/promotions";
    }

    /**
     * Hiển thị chi tiết chương trình khuyến mãi.
     */
@GetMapping("/{id}")
public String promotionDetail(
        @PathVariable("id") long id,
        Principal principal,
        Model model) {

    String username = principal.getName();

    // Lấy dữ liệu danh sách để hiển thị lại trang
    model.addAttribute(
            "promotionList",
            promotionService.promotions(username)
    );

    model.addAttribute(
            "productList",
            promotionService.activeProducts(username)
    );

    model.addAttribute("promotionForm", new ChainPromotionForm());

    // Lấy thông tin chi tiết
    model.addAttribute(
            "promotionDetail",
            promotionService.promotionDetail(username, id)
    );

    model.addAttribute("currentPage", "promotions");

    return "chain/promotions";
}

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable long id, Principal principal, Model model) {
        String username = principal.getName();
        model.addAttribute("currentPage", "promotions");
        model.addAttribute("pageTitle", "Chỉnh sửa khuyến mãi");
        model.addAttribute("promotionList", promotionService.promotions(username));
        model.addAttribute("productList", promotionService.activeProducts(username));
        model.addAttribute("promotionForm", promotionService.promotionFormForEdit(username, id));
        model.addAttribute("editId", id);
        return "chain/promotions";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable long id,
                         @ModelAttribute ChainPromotionForm form,
                         @RequestParam(defaultValue = "NHAP") String action,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        try {
            promotionService.updatePromotion(principal.getName(), id, form, action);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật chương trình khuyến mãi " + form.getMaKhuyenMaiCode()
                            + ("CHO_DUYET".equals(action) ? " và gửi duyệt lại." : "."));
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/chain/promotions";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable long id, Principal principal,
                         RedirectAttributes redirectAttributes) {
        try {
            promotionService.cancelPromotion(principal.getName(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy chương trình khuyến mãi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/chain/promotions";
    }

}
