package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.KeHoachDoanhThu;
import com.nhom6conga.foodchain.modules.accounting.service.KeHoachDoanhThuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/ke-hoach-doanh-thu")
public class KeHoachDoanhThuController {

    private final KeHoachDoanhThuService keHoachDoanhThuService;

    public KeHoachDoanhThuController(
            KeHoachDoanhThuService keHoachDoanhThuService) {
        this.keHoachDoanhThuService = keHoachDoanhThuService;
    }

    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachKeHoach",
                keHoachDoanhThuService.layTatCaKeHoach());
        return "accounting/ke-hoach-doanh-thu";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("keHoachDoanhThu", new KeHoachDoanhThu());
        return "accounting/ke-hoach-doanh-thu-form";
    }

    @PostMapping("/them")
    public String themKeHoach(
            @ModelAttribute("keHoachDoanhThu") KeHoachDoanhThu keHoachDoanhThu,
            RedirectAttributes redirectAttributes) {

        keHoachDoanhThuService.themKeHoach(keHoachDoanhThu);

        redirectAttributes.addFlashAttribute(
                "thongBao", "Thêm kế hoạch doanh thu thành công!");

        return "redirect:/accounting/ke-hoach-doanh-thu";
    }
}