package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtHangHong;
import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuHangHong;
import com.nhom6conga.foodchain.modules.warehouse.repository.*;
import com.nhom6conga.foodchain.modules.warehouse_staff.service.PhieuHangHongNhanVienService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/warehouse-staff/hang-hong")
public class PhieuHangHongNhanVienController {

    private final PhieuHangHongNhanVienService service;
    private final PhieuHangHongRepository phieuRepository;
    private final KhoRepository khoRepository;
    private final NhanVienRepository nhanVienRepository;
    private final TonKhoRepository tonKhoRepository;

    public PhieuHangHongNhanVienController(
            PhieuHangHongNhanVienService service,
            PhieuHangHongRepository phieuRepository,
            KhoRepository khoRepository,
            NhanVienRepository nhanVienRepository,
            TonKhoRepository tonKhoRepository) {

        this.service = service;
        this.phieuRepository = phieuRepository;
        this.khoRepository = khoRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.tonKhoRepository = tonKhoRepository;
    }

    // Danh sách phiếu hàng hỏng
    @GetMapping("/danh-sach")
    public String danhSach(Model model) {
        model.addAttribute("dsPhieuHangHong", phieuRepository.findAll());
        return "warehouse_staff/danh-sach-hang-hong";
    }

    // Mở form tạo phiếu
    @GetMapping("/tao-moi")
    public String taoMoi(Model model) {
        model.addAttribute("dsKho", khoRepository.findAll());
        model.addAttribute("dsNhanVien", nhanVienRepository.findAll());
        return "warehouse_staff/tao-phieu-hang-hong";
    }

    // Lấy sản phẩm và số lượng tồn theo kho
    @GetMapping("/ton-kho/{maKho}")
    @ResponseBody
    public List<Map<String, Object>> layTonKho(@PathVariable Long maKho) {

        List<Object[]> rows =
                tonKhoRepository.findChiTietTonKhoTheoKho(maKho);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> item = new HashMap<>();

            item.put("maKho", row[0]);
            item.put("maSanPham", row[1]);
            item.put("tenSanPham", row[2]);
            item.put("maLoHang", row[3]);
            item.put("maLoCode", row[4]);
            item.put("soLuongTon", row[5]);

            result.add(item);
        }

        return result;
    }

    // Lưu phiếu hàng hỏng
    @PostMapping("/tao-moi")
    public String luuPhieu(
            @RequestParam Long maKho,
            @RequestParam Long maTaoBoi,
            @RequestParam String lyDo,
            @RequestParam(name = "maSanPham") List<Long> dsMaSanPham,
            @RequestParam(name = "maLoHang", required = false) List<String> dsMaLoHang,
            @RequestParam(name = "soLuong") List<BigDecimal> dsSoLuong,
            RedirectAttributes redirectAttributes) {

        try {
            if (dsMaLoHang == null) {
                dsMaLoHang = new ArrayList<>();
            }

            if (dsMaSanPham.size() != dsSoLuong.size()
                    || dsMaSanPham.size() != dsMaLoHang.size()) {
                throw new RuntimeException("Thông tin sản phẩm không đầy đủ.");
            }

            PhieuHangHong phieu = new PhieuHangHong();
            phieu.setMaKho(maKho);
            phieu.setMaTaoBoi(maTaoBoi);
            phieu.setLyDo(lyDo);

            List<CtHangHong> dsChiTiet = new ArrayList<>();

            for (int i = 0; i < dsMaSanPham.size(); i++) {
                CtHangHong ct = new CtHangHong();

                ct.setMaSanPham(dsMaSanPham.get(i));
                ct.setSoLuong(dsSoLuong.get(i));

                String maLo = dsMaLoHang.get(i);
                if (maLo != null && !maLo.isBlank()) {
                    ct.setMaLoHang(Long.valueOf(maLo));
                }

                dsChiTiet.add(ct);
            }

            service.taoPhieuHangHong(phieu, dsChiTiet);

            redirectAttributes.addFlashAttribute(
                    "thongBao", "Tạo phiếu hàng hỏng thành công! Phiếu đang chờ duyệt."
            );

            return "redirect:/warehouse-staff/hang-hong/danh-sach";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
            return "redirect:/warehouse-staff/hang-hong/tao-moi";
        }
    }
}
