package com.nhom6conga.foodchain.modules.accounting.controller;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import com.nhom6conga.foodchain.modules.accounting.service.DeNghiChiPhiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounting/de-nghi-chi-phi")
public class DeNghiChiPhiController {

    private final DeNghiChiPhiService deNghiChiPhiService;

    public DeNghiChiPhiController(DeNghiChiPhiService deNghiChiPhiService) {
        this.deNghiChiPhiService = deNghiChiPhiService;
    }

    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachDeNghiChiPhi",
                deNghiChiPhiService.layTatCaDeNghiChiPhi());
        return "accounting/de-nghi-chi-phi";
    }

    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("deNghiChiPhi", new DeNghiChiPhi());
        return "accounting/de-nghi-chi-phi-form";
    }

    @PostMapping("/them")
    public String themDeNghiChiPhi(
            @ModelAttribute("deNghiChiPhi") DeNghiChiPhi deNghiChiPhi,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            deNghiChiPhiService.themDeNghiChiPhi(deNghiChiPhi);
            redirectAttributes.addFlashAttribute(
                    "thongBao", "Thêm đề nghị chi phí thành công!");
            return "redirect:/accounting/de-nghi-chi-phi";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
            return "accounting/de-nghi-chi-phi-form";
        }
    }
}