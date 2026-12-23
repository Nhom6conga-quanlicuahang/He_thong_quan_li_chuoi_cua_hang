package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.service.TonKhoService;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository.TonKhoHienThi;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.SanPhamRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/warehouse/ton-kho")
public class TonKhoController {

    private final TonKhoService tonKhoService;
    private final KhoRepository khoRepository;
    private final SanPhamRepository sanPhamRepository;

    public TonKhoController(TonKhoService tonKhoService, KhoRepository khoRepository,
                            SanPhamRepository sanPhamRepository) {
        this.tonKhoService = tonKhoService;
        this.khoRepository = khoRepository;
        this.sanPhamRepository = sanPhamRepository;
    }

    // Hiển thị toàn bộ danh sách tồn kho
    @GetMapping
    public String getAllTonKho(Model model) {
        List<TonKhoHienThi> danhSachTonKho = tonKhoService.getTonKhoForDisplay(null, null);

        themDanhSachTonKho(model, danhSachTonKho);

        return "warehouse/ton-kho";
    }

    // Tìm tồn kho theo mã kho
    @GetMapping("/theo-kho")
    public String getTonKhoByMaKho(
            @RequestParam Long maKho,
            Model model) {

        if (maKho == null || maKho <= 0) {
            model.addAttribute("errorMessage", "Mã kho phải là số nguyên dương lớn hơn 0.");
            themDanhSachTonKho(model, tonKhoService.getTonKhoForDisplay(null, null));
            return "warehouse/ton-kho";
        }

        List<TonKhoHienThi> danhSachTonKho = tonKhoService.getTonKhoForDisplay(maKho, null);

        themDanhSachTonKho(model, danhSachTonKho);

        return "warehouse/ton-kho";
    }

    // Tìm tồn kho theo mã sản phẩm
    @GetMapping("/theo-san-pham")
    public String getTonKhoByMaSanPham(
            @RequestParam Long maSanPham,
            Model model) {

        if (maSanPham == null || maSanPham <= 0) {
            model.addAttribute("errorMessage", "Mã sản phẩm phải là số nguyên dương lớn hơn 0.");
            themDanhSachTonKho(model, tonKhoService.getTonKhoForDisplay(null, null));
            return "warehouse/ton-kho";
        }

        List<TonKhoHienThi> danhSachTonKho = tonKhoService.getTonKhoForDisplay(null, maSanPham);

        themDanhSachTonKho(model, danhSachTonKho);

        return "warehouse/ton-kho";
    }

    private void themDanhSachTonKho(Model model, List<TonKhoHienThi> danhSachTonKho) {
        NumberFormat dinhDangSo = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        dinhDangSo.setGroupingUsed(true);
        dinhDangSo.setMaximumFractionDigits(3);
        dinhDangSo.setMinimumFractionDigits(0);
        Map<Long, String> soLuongHienThi = new HashMap<>();
        for (TonKhoHienThi tonKho : danhSachTonKho) {
            soLuongHienThi.put(tonKho.getMaTonKho(), dinhDangSo.format(tonKho.getSoLuong()));
        }
        model.addAttribute("danhSachTonKho", danhSachTonKho);
        model.addAttribute("soLuongTonHienThi", soLuongHienThi);
        model.addAttribute("danhSachKho", khoRepository.findAll());
        model.addAttribute("danhSachSanPham", sanPhamRepository.findByTrangThai("DANG_KINH_DOANH"));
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
