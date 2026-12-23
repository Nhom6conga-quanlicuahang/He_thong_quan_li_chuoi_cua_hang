
package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.LoHang;
import com.nhom6conga.foodchain.modules.warehouse.service.LoHangService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/warehouse/lo-hang")
public class LoHangController {

    private final LoHangService loHangService;

    public LoHangController(LoHangService loHangService) {
        this.loHangService = loHangService;
    }

    // Hiển thị danh sách và thông tin lô hàng đang cập nhật
    @GetMapping
    public String danhSachLoHang(
            @RequestParam(required = false) Long editId,
            Model model) {

        model.addAttribute("dsLoHang",
                loHangService.getDanhSachLoHang());
        model.addAttribute("sanPhamNames",
                loHangService.getSanPhamNameMap());
        model.addAttribute("khoNames",
                loHangService.getKhoNameMap());

        if (editId != null) {
            model.addAttribute("loHangDangSua",
                    loHangService.getLoHangById(editId));
        }

        return "warehouse/quan-ly-lo-hang";
    }

    // Cập nhật thông tin lô hàng
    @PostMapping("/cap-nhat/{maLoHang}")
    public String capNhatLoHang(
            @PathVariable Long maLoHang,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate ngaySanXuat,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hanSuDung,

            RedirectAttributes redirectAttributes) {

        try {
            loHangService.capNhatThongTinLoHang(
                    maLoHang, ngaySanXuat, hanSuDung);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Cập nhật thông tin lô hàng thành công!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());

            return "redirect:/warehouse/lo-hang?editId=" + maLoHang;
        }

        return "redirect:/warehouse/lo-hang";
    }
}
