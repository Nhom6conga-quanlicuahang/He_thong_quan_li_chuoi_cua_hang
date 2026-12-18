
package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.service.LichSuTonKhoService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/warehouse/lich-su-ton-kho")
public class LichSuTonKhoController {

    private final LichSuTonKhoService lichSuService;
    private final KhoRepository khoRepository;

    public LichSuTonKhoController(
            LichSuTonKhoService lichSuService,
            KhoRepository khoRepository) {

        this.lichSuService = lichSuService;
        this.khoRepository = khoRepository;
    }

    @GetMapping
    public String hienThiLichSu(
            @RequestParam(required = false) Long maKho,
            @RequestParam(required = false) String loaiBienDong,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,
            Model model) {

        model.addAttribute("dsKho", khoRepository.findAll());
        model.addAttribute("maKho", maKho);
        model.addAttribute("loaiBienDong", loaiBienDong);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        if (maKho != null) {
            try {
                model.addAttribute(
                        "dsLichSu",
                        lichSuService.timLichSu(
                                maKho, loaiBienDong, tuNgay, denNgay
                        )
                );
            } catch (Exception e) {
                model.addAttribute("loi", e.getMessage());
            }
        }

        return "warehouse/lich-su-ton-kho";
    }
}
