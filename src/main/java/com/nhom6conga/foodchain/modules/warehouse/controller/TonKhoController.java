package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.TonKho;
import com.nhom6conga.foodchain.modules.warehouse.service.TonKhoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/warehouse/ton-kho")
public class TonKhoController {

    private final TonKhoService tonKhoService;

    public TonKhoController(TonKhoService tonKhoService) {
        this.tonKhoService = tonKhoService;
    }

    // Hiển thị toàn bộ danh sách tồn kho
    @GetMapping
    public String getAllTonKho(Model model) {
        List<TonKho> danhSachTonKho = tonKhoService.getAllTonKho();

        model.addAttribute("danhSachTonKho", danhSachTonKho);

        return "warehouse/ton-kho";
    }

    // Tìm tồn kho theo mã kho
    @GetMapping("/theo-kho")
    public String getTonKhoByMaKho(
            @RequestParam Long maKho,
            Model model) {

        if (maKho == null || maKho <= 0) {
            model.addAttribute("errorMessage", "Mã kho phải là số nguyên dương lớn hơn 0.");
            model.addAttribute("danhSachTonKho", tonKhoService.getAllTonKho());
            return "warehouse/ton-kho";
        }

        List<TonKho> danhSachTonKho =
                tonKhoService.getTonKhoByMaKho(maKho);

        model.addAttribute("danhSachTonKho", danhSachTonKho);

        return "warehouse/ton-kho";
    }

    // Tìm tồn kho theo mã sản phẩm
    @GetMapping("/theo-san-pham")
    public String getTonKhoByMaSanPham(
            @RequestParam Long maSanPham,
            Model model) {

        if (maSanPham == null || maSanPham <= 0) {
            model.addAttribute("errorMessage", "Mã sản phẩm phải là số nguyên dương lớn hơn 0.");
            model.addAttribute("danhSachTonKho", tonKhoService.getAllTonKho());
            return "warehouse/ton-kho";
        }

        List<TonKho> danhSachTonKho =
                tonKhoService.getTonKhoByMaSanPham(maSanPham);

        model.addAttribute("danhSachTonKho", danhSachTonKho);

        return "warehouse/ton-kho";
    }

    // Hiển thị danh sách cảnh báo tồn kho
    @GetMapping("/canh-bao")
    public String getCanhBaoTonKho(Model model) {

        List<Object[]> danhSachCanhBao =
                tonKhoService.getSanPhamDuoiMucTonToiThieu();

        model.addAttribute("danhSachCanhBao", danhSachCanhBao);

        return "warehouse/canh-bao-ton-kho";
    }

    // Hiển thị danh sách lô hàng sắp hết hạn
    @GetMapping("/sap-het-han")
    public String getLoHangSapHetHan(Model model) {

        List<Object[]> danhSachLoHangSapHetHan =
                tonKhoService.getLoHangSapHetHan();

        model.addAttribute(
                "danhSachLoHangSapHetHan",
                danhSachLoHangSapHetHan
        );

        return "warehouse/canh-bao-lo-hang";
    }
}
