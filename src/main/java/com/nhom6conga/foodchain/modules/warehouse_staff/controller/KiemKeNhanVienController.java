package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuKiemKe;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.service.PhieuKiemKeService;
import com.nhom6conga.foodchain.modules.warehouse.service.TonKhoService;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse-staff/kiem-ke")
public class KiemKeNhanVienController {

    private final PhieuKiemKeRepository phieuKiemKeRepository;
    private final CtKiemKeRepository ctKiemKeRepository;
    private final PhieuKiemKeService phieuKiemKeService;
    private final TonKhoService tonKhoService;

    public KiemKeNhanVienController(
            PhieuKiemKeRepository phieuKiemKeRepository,
            CtKiemKeRepository ctKiemKeRepository,
            PhieuKiemKeService phieuKiemKeService,
            TonKhoService tonKhoService) {

        this.phieuKiemKeRepository = phieuKiemKeRepository;
        this.ctKiemKeRepository = ctKiemKeRepository;
        this.phieuKiemKeService = phieuKiemKeService;
        this.tonKhoService = tonKhoService;
    }

    // Hiển thị danh sách kế hoạch đang chờ nhân viên thực hiện
    @GetMapping("/ke-hoach")
    public String hienThiDanhSachKeHoach(Model model) {

        List<PhieuKiemKe> dsKeHoach =
                phieuKiemKeRepository.findAllByOrderByNgayKiemKeDesc()
                        .stream()
                        .filter(phieu -> "NHAP".equals(phieu.getTrangThai()))
                        .toList();

        model.addAttribute("dsKeHoach", dsKeHoach);

        return "warehouse_staff/danh-sach-ke-hoach";
    }

    // Hiển thị chi tiết kế hoạch để nhân viên kiểm kê
    @GetMapping("/chi-tiet/{maKiemKe}")
    public String hienThiChiTiet(
            @PathVariable Long maKiemKe,
            Model model) {

        var ketQua = phieuKiemKeRepository.findById(maKiemKe);

        if (ketQua.isEmpty()) {
            return "redirect:/warehouse-staff/kiem-ke/ke-hoach";
        }

        PhieuKiemKe phieu = ketQua.get();

        // Chỉ cho nhập kết quả khi phiếu còn ở trạng thái NHAP
        if (!"NHAP".equals(phieu.getTrangThai())) {
            return "redirect:/warehouse-staff/kiem-ke/ke-hoach";
        }

        model.addAttribute("phieuKiemKe", phieu);

        model.addAttribute(
                "dsSanPham",
                tonKhoService.getChiTietTonKhoTheoKho(phieu.getMaKho())
        );

        return "warehouse_staff/chi-tiet-kiem-ke";
    }

    // Nhân viên gửi kết quả kiểm kê
    @PostMapping("/chi-tiet/{maKiemKe}/ket-qua")
    public String luuKetQua(
            @PathVariable Long maKiemKe,
            @RequestParam List<Long> maSanPham,
            @RequestParam List<String> maLoHang,
            @RequestParam List<BigDecimal> soLuongThucTe,
            @RequestParam(required = false) List<String> lyDoChenhLech,
            RedirectAttributes redirectAttributes) {

        try {
            phieuKiemKeService.luuKetQua(
                    maKiemKe,
                    maSanPham,
                    maLoHang,
                    soLuongThucTe,
                    lyDoChenhLech
            );

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Gửi kết quả kiểm kê thành công! Phiếu đang chờ quản lý duyệt."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse-staff/kiem-ke/chi-tiet/" + maKiemKe;
    }
}
