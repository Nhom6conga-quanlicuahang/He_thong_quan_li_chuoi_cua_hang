package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuXuat;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuXuat;
import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuHangHong;

import com.nhom6conga.foodchain.modules.warehouse.repository.NhanVienRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuXuatRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuHangHongRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository;

import com.nhom6conga.foodchain.modules.warehouse_staff.service.PhieuXuatNhanVienService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse-staff/phieu-xuat")
public class PhieuXuatNhanVienController {

    private final PhieuXuatNhanVienService phieuXuatNhanVienService;
    private final PhieuXuatRepository phieuXuatRepository;
    private final PhieuHangHongRepository phieuHangHongRepository;
    private final KhoRepository khoRepository;
    private final NhanVienRepository nhanVienRepository;
    private final TonKhoRepository tonKhoRepository;

    public PhieuXuatNhanVienController(
            PhieuXuatNhanVienService phieuXuatNhanVienService,
            PhieuXuatRepository phieuXuatRepository,
            PhieuHangHongRepository phieuHangHongRepository,
            KhoRepository khoRepository,
            NhanVienRepository nhanVienRepository,
            TonKhoRepository tonKhoRepository) {

        this.phieuXuatNhanVienService = phieuXuatNhanVienService;
        this.phieuXuatRepository = phieuXuatRepository;
        this.phieuHangHongRepository = phieuHangHongRepository;
        this.khoRepository = khoRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.tonKhoRepository = tonKhoRepository;
    }

    // Hiển thị danh sách phiếu xuất và phiếu hàng hỏng
    @GetMapping("/danh-sach")
    public String hienThiDanhSach(Model model) {

        List<Map<String, Object>> danhSach = new ArrayList<>();

        // Lấy phiếu xuất thông thường
        List<PhieuXuat> dsPhieuXuat = phieuXuatRepository.findAll();

        for (PhieuXuat phieu : dsPhieuXuat) {

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("maPhieu", phieu.getMaPhieuXuat());
            item.put("soPhieu", phieu.getSoChungTu());
            item.put("maKho", phieu.getMaKho());
            item.put("maNhanVien", phieu.getMaNhanVien());
            item.put("loaiXuat", phieu.getLoaiXuat());
            item.put("ngayLap", phieu.getNgayXuat());
            item.put("lyDo", phieu.getLyDo());
            item.put("trangThai", phieu.getTrangThai());

            danhSach.add(item);
        }

        // Lấy phiếu hàng hỏng
        List<PhieuHangHong> dsHangHong =
                phieuHangHongRepository.findAll();

        for (PhieuHangHong phieu : dsHangHong) {

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("maPhieu", phieu.getMaHangHong());
            item.put("soPhieu", phieu.getSoPhieu());
            item.put("maKho", phieu.getMaKho());
            item.put("maNhanVien", phieu.getMaTaoBoi());
            item.put("loaiXuat", "HANG_HONG");
            item.put("ngayLap", phieu.getNgayLap());
            item.put("lyDo", phieu.getLyDo());
            item.put("trangThai", phieu.getTrangThai());

            danhSach.add(item);
        }

        model.addAttribute("dsPhieuXuat", danhSach);

        return "warehouse_staff/danh-sach-phieu-xuat";
    }

    // Hiển thị form tạo phiếu xuất
    @GetMapping("/tao-moi")
    public String hienThiFormTaoPhieu(Model model) {

        model.addAttribute("dsKho", khoRepository.findAll());
        model.addAttribute("dsNhanVien", nhanVienRepository.findAll());

        return "warehouse_staff/tao-phieu-xuat";
    }

    // Lấy sản phẩm và lô hàng còn tồn theo kho
    @GetMapping("/ton-kho/{maKho}")
    @ResponseBody
    public List<Map<String, Object>> layTonKhoTheoKho(
            @PathVariable Long maKho) {

        List<Object[]> ketQua =
                tonKhoRepository.findChiTietTonKhoTheoKho(maKho);

        List<Map<String, Object>> danhSach = new ArrayList<>();

        for (Object[] dong : ketQua) {

            Map<String, Object> item = new HashMap<>();

            item.put("maKho", dong[0]);
            item.put("maSanPham", dong[1]);
            item.put("tenSanPham", dong[2]);
            item.put("maLoHang", dong[3]);
            item.put("maLoCode", dong[4]);
            item.put("soLuongTon", dong[5]);

            danhSach.add(item);
        }

        return danhSach;
    }

    // Nhân viên gửi phiếu xuất
    @PostMapping("/tao-moi")
    public String taoPhieuXuat(
            @RequestParam Long maKho,
            @RequestParam Long maNhanVien,
            @RequestParam String loaiXuat,
            @RequestParam(required = false) String lyDo,
            @RequestParam List<Long> maSanPham,
            @RequestParam List<String> maLoHang,
            @RequestParam List<BigDecimal> soLuong,
            RedirectAttributes redirectAttributes) {

        try {

            if (maSanPham.size() != soLuong.size()
                    || maSanPham.size() != maLoHang.size()) {

                throw new IllegalArgumentException(
                        "Thông tin sản phẩm xuất không đầy đủ!");
            }

            PhieuXuat phieu = new PhieuXuat();

            phieu.setMaKho(maKho);
            phieu.setMaNhanVien(maNhanVien);
            phieu.setLoaiXuat(loaiXuat);
            phieu.setLyDo(lyDo);

            List<CtPhieuXuat> dsChiTiet = new ArrayList<>();

            for (int i = 0; i < maSanPham.size(); i++) {

                CtPhieuXuat chiTiet = new CtPhieuXuat();

                chiTiet.setMaSanPham(maSanPham.get(i));

                String maLo = maLoHang.get(i);

                if (maLo != null && !maLo.isBlank()) {
                    chiTiet.setMaLoHang(Long.valueOf(maLo));
                }

                chiTiet.setSoLuong(soLuong.get(i));

                dsChiTiet.add(chiTiet);
            }

            PhieuXuat phieuDaLuu =
                    phieuXuatNhanVienService.taoPhieuXuat(
                            phieu,
                            dsChiTiet
                    );

            if ("HANG_HONG".equals(loaiXuat)) {

                redirectAttributes.addFlashAttribute(
                        "thongBao",
                        "Ghi nhận hàng hỏng thành công! Phiếu đang chờ quản lý duyệt."
                );

            } else {

                redirectAttributes.addFlashAttribute(
                        "thongBao",
                        "Tạo phiếu xuất thành công! Số chứng từ: "
                                + phieuDaLuu.getSoChungTu()
                                + ". Phiếu đang chờ quản lý duyệt."
                );
            }

            return "redirect:/warehouse-staff/phieu-xuat/danh-sach";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("loi", e.getMessage());

            return "redirect:/warehouse-staff/phieu-xuat/tao-moi";

        } catch (Exception e) {

            e.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "loi",
                    "Không thể tạo phiếu xuất. Vui lòng kiểm tra lại thông tin!"
            );

            return "redirect:/warehouse-staff/phieu-xuat/tao-moi";
        }
    }
}
