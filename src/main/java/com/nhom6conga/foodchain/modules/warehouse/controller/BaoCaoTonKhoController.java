
package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.service.BaoCaoTonKhoService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/warehouse/bao-cao")
public class BaoCaoTonKhoController {

    private final BaoCaoTonKhoService baoCaoService;
    private final KhoRepository khoRepository;

    public BaoCaoTonKhoController(
            BaoCaoTonKhoService baoCaoService,
            KhoRepository khoRepository) {

        this.baoCaoService = baoCaoService;
        this.khoRepository = khoRepository;
    }

    // Hiển thị trang báo cáo nhập - xuất - tồn
    @GetMapping("/nhap-xuat-ton")
    public String hienThiBaoCao(
            @RequestParam(required = false) Long maKho,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,
            Model model) {

        model.addAttribute("dsKho", khoRepository.findAll());

        model.addAttribute("maKho", maKho);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        if (maKho != null && tuNgay != null && denNgay != null) {
            try {
                model.addAttribute(
                        "dsBaoCao",
                        baoCaoService.layBaoCao(maKho, tuNgay, denNgay)
                );
            } catch (Exception e) {
                model.addAttribute("loi", e.getMessage());
            }
        }

        return "warehouse/bao-cao-nhap-xuat-ton";
    }
}
