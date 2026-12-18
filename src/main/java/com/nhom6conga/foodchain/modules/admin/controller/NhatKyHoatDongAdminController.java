package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.NhatKyHoatDongAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/activity-logs")
public class NhatKyHoatDongAdminController {

    private final NhatKyHoatDongAdminService nhatKyService;

    public NhatKyHoatDongAdminController(
            NhatKyHoatDongAdminService nhatKyService) {
        this.nhatKyService = nhatKyService;
    }

    @GetMapping
    public String hienThiDanhSach(
            Authentication authentication,
            Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("logs", nhatKyService.layDanhSachMoiNhat());
        return "admin/activity-logs";
    }
}