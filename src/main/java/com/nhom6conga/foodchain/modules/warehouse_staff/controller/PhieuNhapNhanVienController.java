package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuNhap;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuNhap;
import com.nhom6conga.foodchain.modules.warehouse.repository.NhanVienRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuNhapRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.NhaCungCapRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.SanPhamRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.LoHangRepository;
import com.nhom6conga.foodchain.modules.warehouse_staff.service.PhieuNhapNhanVienService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse-staff/phieu-nhap")
public class PhieuNhapNhanVienController {

    private final PhieuNhapNhanVienService phieuNhapNhanVienService;
    private final PhieuNhapRepository phieuNhapRepository;
    private final KhoRepository khoRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final SanPhamRepository sanPhamRepository;
    private final NhanVienRepository nhanVienRepository;
    private final LoHangRepository loHangRepository;

    public PhieuNhapNhanVienController(
            PhieuNhapNhanVienService phieuNhapNhanVienService,
            PhieuNhapRepository phieuNhapRepository,
            KhoRepository khoRepository,
            NhaCungCapRepository nhaCungCapRepository,
            SanPhamRepository sanPhamRepository,
            NhanVienRepository nhanVienRepository,
            LoHangRepository loHangRepository) {

        this.phieuNhapNhanVienService = phieuNhapNhanVienService;
        this.phieuNhapRepository = phieuNhapRepository;
        this.khoRepository = khoRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.loHangRepository = loHangRepository;
    }

    // Hiển thị danh sách phiếu nhập
    @GetMapping("/danh-sach")
    public String hienThiDanhSach(Model model) {

        List<PhieuNhap> dsPhieuNhap =
                phieuNhapRepository.findAll();

        model.addAttribute("dsPhieuNhap", dsPhieuNhap);

        return "warehouse_staff/danh-sach-phieu-nhap";
    }

    // Hiển thị form tạo phiếu nhập
    @GetMapping("/tao-moi")
    public String hienThiFormTaoPhieu(Model model) {

        model.addAttribute("dsKho", khoRepository.findAll());
        model.addAttribute("dsNhaCungCap", nhaCungCapRepository.findAll());
        model.addAttribute("dsSanPham", sanPhamRepository.findAll());
        model.addAttribute("dsNhanVien", nhanVienRepository.findAll());
        model.addAttribute("dsLoHang", loHangRepository.findAll());

        return "warehouse_staff/tao-phieu-nhap";
    }

    // Nhân viên gửi phiếu nhập
    @PostMapping("/tao-moi")
    public String taoPhieuNhap(

            @RequestParam Long maKho,
            @RequestParam(required = false) String maNhaCungCap,
            @RequestParam Long maNhanVien,
            @RequestParam String loaiNhap,
            @RequestParam(required = false) String ghiChu,

            @RequestParam List<Long> maSanPham,
            @RequestParam List<String> maLoHang,
            @RequestParam List<BigDecimal> soLuong,
            @RequestParam List<BigDecimal> donGia,

            RedirectAttributes redirectAttributes) {
                System.out.println("========== DA VAO HAM TAO PHIEU NHAP ==========");

        try {
            System.out.println("Số sản phẩm: " + maSanPham.size());
            System.out.println("Số mã lô: " + maLoHang.size());
            System.out.println("Số lượng: " + soLuong.size());
            System.out.println("Đơn giá: " + donGia.size());

            // Kiểm tra số dòng chi tiết
            if (maSanPham.size() != soLuong.size()
                    || maSanPham.size() != donGia.size()
                    || maSanPham.size() != maLoHang.size()) {

                throw new IllegalArgumentException(
                        "Thông tin sản phẩm nhập không đầy đủ!");
            }

            // Tạo đối tượng phiếu nhập
            PhieuNhap phieu = new PhieuNhap();

            phieu.setMaKho(maKho);

            if (maNhaCungCap != null && !maNhaCungCap.isBlank()) {
                phieu.setMaNhaCungCap(Long.valueOf(maNhaCungCap));
            }

            phieu.setMaNhanVien(maNhanVien);
            phieu.setLoaiNhap(loaiNhap);
            phieu.setGhiChu(ghiChu);

            // Tạo danh sách chi tiết phiếu nhập
            List<CtPhieuNhap> dsChiTiet = new ArrayList<>();

            for (int i = 0; i < maSanPham.size(); i++) {

                CtPhieuNhap chiTiet = new CtPhieuNhap();

                chiTiet.setMaSanPham(maSanPham.get(i));

                String maLo = maLoHang.get(i);

                if (maLo != null && !maLo.isBlank()) {
                    chiTiet.setMaLoHang(Long.valueOf(maLo));
                }

                chiTiet.setSoLuong(soLuong.get(i));
                chiTiet.setDonGia(donGia.get(i));

                dsChiTiet.add(chiTiet);
            }

            // Gọi Service xử lý nghiệp vụ
            PhieuNhap phieuDaLuu = phieuNhapNhanVienService.taoPhieuNhap(
                    phieu,
                    dsChiTiet
            );

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Tạo phiếu nhập thành công! Số chứng từ: "
                            + phieuDaLuu.getSoChungTu()
                            + ". Phiếu đang chờ quản lý duyệt."
            );

            return "redirect:/warehouse-staff/phieu-nhap/danh-sach";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );

            return "redirect:/warehouse-staff/phieu-nhap/tao-moi";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "loi",
                    "Không thể tạo phiếu nhập. Vui lòng kiểm tra lại thông tin!"
            );

            return "redirect:/warehouse-staff/phieu-nhap/tao-moi";
        }
    }
}
