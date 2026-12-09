
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.service.DirectorApprovalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/director/approvals")
public class DirectorApprovalController {

    private final DirectorApprovalService approvalService;

    public DirectorApprovalController(
            DirectorApprovalService approvalService
    ) {
        this.approvalService = approvalService;
    }

    @GetMapping
    public String index(
            @RequestParam(required = false, defaultValue = "ALL") String status,
            Model model
    ) {
        model.addAttribute(
                "approvals",
                approvalService.getApprovalsByStatus(status)
        );

        model.addAttribute("selectedStatus", status);
        model.addAttribute("currentPage", "approvals");
        model.addAttribute("pageTitle", "Phê duyệt đề xuất");

        return "director/approvals";
    }

    @PostMapping("/approve")
    public String approve(
            @RequestParam String type,
            @RequestParam Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Long maTaiKhoan = getCurrentAccountId(session);

            approvalService.approve(type, id, maTaiKhoan);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Phê duyệt đề xuất thành công."
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/director/approvals";
    }

    @PostMapping("/reject")
    public String reject(
            @RequestParam String type,
            @RequestParam Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Long maTaiKhoan = getCurrentAccountId(session);

            approvalService.reject(type, id, maTaiKhoan);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã từ chối đề xuất."
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/director/approvals";
    }

    private Long getCurrentAccountId(HttpSession session) {
        Object value = session.getAttribute("maTaiKhoan");

        if (value == null) {
            value = session.getAttribute("ma_tai_khoan");
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        throw new IllegalStateException(
                "Không tìm thấy mã tài khoản trong session. "
                + "Cần đồng bộ tên session với chức năng đăng nhập."
        );
    }
}
