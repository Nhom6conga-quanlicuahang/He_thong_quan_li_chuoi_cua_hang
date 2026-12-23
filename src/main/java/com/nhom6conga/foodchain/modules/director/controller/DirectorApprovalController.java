
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.service.DirectorApprovalService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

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
            @RequestParam(required = false, defaultValue = "CHO_DUYET") String status,
            @RequestParam(required = false, defaultValue = "ALL") String store,
            @RequestParam(required = false, defaultValue = "ALL") String type,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE
            ) java.time.LocalDate fromDate,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE
            ) java.time.LocalDate toDate,
            Model model
    ) {
        var allApprovals = approvalService.getAllApprovals();
        model.addAttribute("totalApprovals", allApprovals.size());

        model.addAttribute(
                "pendingApprovals",
                allApprovals.stream()
                        .filter(a -> "CHO_DUYET".equals(a.trangThai()))
                        .count()
        );

        model.addAttribute(
                "approvedApprovals",
                allApprovals.stream()
                        .filter(a -> "DA_DUYET".equals(a.trangThai())
                                || "DANG_AP_DUNG".equals(a.trangThai()))
                        .count()
        );

        model.addAttribute(
                "rejectedApprovals",
                allApprovals.stream()
                        .filter(a -> "TU_CHOI".equals(a.trangThai()))
                        .count()
        );
        model.addAttribute(
                "approvals",
                approvalService.filterApprovals(
                        allApprovals, status, store, type, fromDate, toDate
                )
        );

        model.addAttribute("stores", approvalService.getStoreOptions(allApprovals));

        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedStore", store);
        model.addAttribute("selectedType", type);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        model.addAttribute("currentPage", "approvals");
        model.addAttribute("pageTitle", "Phê duyệt đề xuất");

        return "director/approvals";
    }

    @PostMapping("/approve")
    public String approve(
            @RequestParam String type,
            @RequestParam Long id,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if ("NHAP_HANG".equals(type)) {
                throw new IllegalArgumentException("Giám đốc chỉ xem đề nghị nhập hàng; quản lý chuỗi phụ trách xử lý.");
            }
            String username = getCurrentUsername(principal);

            approvalService.approve(type, id, username);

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
            @RequestParam String lyDo,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if ("NHAP_HANG".equals(type)) {
                throw new IllegalArgumentException("Giám đốc chỉ xem đề nghị nhập hàng; quản lý chuỗi phụ trách xử lý.");
            }
            String username = getCurrentUsername(principal);

            approvalService.reject(type, id, username, lyDo);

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

    private String getCurrentUsername(Principal principal) {
        if (principal == null || principal.getName() == null
                || principal.getName().isBlank()) {
            throw new IllegalStateException(
                    "Không xác định được tài khoản đang đăng nhập."
            );
        }
        return principal.getName();
    }

    @GetMapping("/detail")
    @ResponseBody
    public Map<String, Object> detail(
            @RequestParam String type,
            @RequestParam Long id
    ) {
        return approvalService.getApprovalDetail(type, id);
    }
}
