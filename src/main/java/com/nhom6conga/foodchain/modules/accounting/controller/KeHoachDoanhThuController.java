package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.KeHoachDoanhThu;
import com.nhom6conga.foodchain.modules.accounting.service.KeHoachDoanhThuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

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
        List<KeHoachDoanhThu> danhSachKeHoach = keHoachDoanhThuService.layTatCaKeHoach();
        model.addAttribute("danhSachKeHoach", danhSachKeHoach);
        model.addAttribute("soKeHoachChoDuyet", danhSachKeHoach.stream()
                .filter(keHoach -> "CHO_DUYET".equals(keHoach.getTrangThai()))
                .count());
        model.addAttribute("soKeHoachDaDuyet", danhSachKeHoach.stream()
                .filter(keHoach -> "DA_DUYET".equals(keHoach.getTrangThai()))
                .count());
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
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            keHoachDoanhThuService.themKeHoach(keHoachDoanhThu);
            redirectAttributes.addFlashAttribute(
                    "thongBao", "Thêm kế hoạch doanh thu thành công! Kế hoạch đã gửi Giám đốc phê duyệt.");
            return "redirect:/accounting/ke-hoach-doanh-thu";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
            return "accounting/ke-hoach-doanh-thu-form";
        }
    }
}