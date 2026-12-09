package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.*;
import com.nhom6conga.foodchain.modules.warehouse.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PhieuNhapService {

    private final PhieuNhapRepository phieuNhapRepository;
    private final CtPhieuNhapRepository ctPhieuNhapRepository;
    private final TonKhoRepository tonKhoRepository;
    private final BienDongTonKhoRepository bienDongTonKhoRepository;

    private final KhoRepository khoRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SanPhamRepository sanPhamRepository;
    private final LoHangRepository loHangRepository;

    public PhieuNhapService(
            PhieuNhapRepository phieuNhapRepository,
            CtPhieuNhapRepository ctPhieuNhapRepository,
            TonKhoRepository tonKhoRepository,
            BienDongTonKhoRepository bienDongTonKhoRepository,
            KhoRepository khoRepository,
            NhaCungCapRepository nhaCungCapRepository,
            NhanVienRepository nhanVienRepository,
            SanPhamRepository sanPhamRepository,
            LoHangRepository loHangRepository) {

        this.phieuNhapRepository = phieuNhapRepository;
        this.ctPhieuNhapRepository = ctPhieuNhapRepository;
        this.tonKhoRepository = tonKhoRepository;
        this.bienDongTonKhoRepository = bienDongTonKhoRepository;

        this.khoRepository = khoRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.loHangRepository = loHangRepository;
    }

    // Lấy danh sách phiếu nhập đang chờ duyệt
    public List<Map<String, Object>> getPhieuNhapChoDuyet() {

        List<Map<String, Object>> ketQua = new ArrayList<>();

        List<PhieuNhap> dsPhieuNhap = phieuNhapRepository.findAll()
                .stream()
                .filter(phieu -> "NHAP".equals(phieu.getTrangThai()))
                .toList();

        for (PhieuNhap phieu : dsPhieuNhap) {

            Map<String, Object> item = new HashMap<>();

            item.put("maPhieuNhap", phieu.getMaPhieuNhap());
            item.put("soChungTu", phieu.getSoChungTu());
            item.put("maKho", phieu.getMaKho());
            item.put("maNhaCungCap", phieu.getMaNhaCungCap());
            item.put("maNhanVien", phieu.getMaNhanVien());
            item.put("ngayNhap", phieu.getNgayNhap());
            item.put("loaiNhap", phieu.getLoaiNhap());
            item.put("tongTien", phieu.getTongTien());
            item.put("ghiChu", phieu.getGhiChu());
            item.put("trangThai", phieu.getTrangThai());

            // Lấy tên kho
            String tenKho = khoRepository.findById(phieu.getMaKho())
                    .map(Kho::getTenKho)
                    .orElse("Không xác định");

            item.put("tenKho", tenKho);

            // Lấy tên nhà cung cấp
            String tenNhaCungCap = "Không có";

            if (phieu.getMaNhaCungCap() != null) {
                tenNhaCungCap = nhaCungCapRepository
                        .findById(phieu.getMaNhaCungCap())
                        .map(NhaCungCap::getTenNhaCungCap)
                        .orElse("Không xác định");
            }

            item.put("tenNhaCungCap", tenNhaCungCap);

            // Lấy thông tin nhân viên lập phiếu
            String tenNhanVien = nhanVienRepository
                    .findById(phieu.getMaNhanVien())
                    .map(nv -> nv.getMaNhanVienCode() + " - " + nv.getHoTen())
                    .orElse("Không xác định");

            item.put("tenNhanVien", tenNhanVien);

            ketQua.add(item);
        }

        return ketQua;
    }

    // Lấy chi tiết phiếu nhập kèm tên sản phẩm và mã lô
    public List<Map<String, Object>> getChiTietPhieuNhap(Long maPhieuNhap) {

        if (maPhieuNhap == null) {
            throw new IllegalArgumentException(
                    "Mã phiếu nhập không hợp lệ!");
        }

        phieuNhapRepository.findById(maPhieuNhap)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu nhập không tồn tại!"));

        List<CtPhieuNhap> dsChiTiet =
                ctPhieuNhapRepository.findByMaPhieuNhap(maPhieuNhap);

        List<Map<String, Object>> ketQua = new ArrayList<>();

        for (CtPhieuNhap ct : dsChiTiet) {

            Map<String, Object> item = new HashMap<>();

            item.put("maCtNhap", ct.getMaCtNhap());
            item.put("maSanPham", ct.getMaSanPham());
            item.put("maLoHang", ct.getMaLoHang());
            item.put("soLuong", ct.getSoLuong());
            item.put("donGia", ct.getDonGia());
            item.put("thanhTien", ct.getThanhTien());

            // Lấy tên sản phẩm
            String tenSanPham = sanPhamRepository
                    .findById(ct.getMaSanPham())
                    .map(SanPham::getTenSanPham)
                    .orElse("Không xác định");

            item.put("tenSanPham", tenSanPham);

            // Lấy mã lô hàng
            String maLoCode = "Không có";

            if (ct.getMaLoHang() != null) {
                maLoCode = loHangRepository
                        .findById(ct.getMaLoHang())
                        .map(LoHang::getMaLoCode)
                        .orElse("Không xác định");
            }

            item.put("maLoCode", maLoCode);

            ketQua.add(item);
        }

        return ketQua;
    }

    // Duyệt phiếu nhập, cập nhật tồn kho và ghi lịch sử biến động
    @Transactional
    public void duyetPhieuNhap(Long maPhieuNhap) {

        PhieuNhap phieu = phieuNhapRepository.findById(maPhieuNhap)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu nhập không tồn tại!"));

        if (!"NHAP".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được duyệt phiếu đang chờ duyệt!");
        }

        List<CtPhieuNhap> dsChiTiet =
                ctPhieuNhapRepository.findByMaPhieuNhap(maPhieuNhap);

        if (dsChiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu nhập chưa có sản phẩm!");
        }

        for (CtPhieuNhap chiTiet : dsChiTiet) {

            if (chiTiet.getSoLuong() == null
                    || chiTiet.getSoLuong()
                            .compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Số lượng nhập phải lớn hơn 0!");
            }

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(),
                            chiTiet.getMaSanPham(),
                            chiTiet.getMaLoHang())
                    .orElse(null);

            if (tonKho == null) {

                tonKho = new TonKho();

                tonKho.setMaKho(phieu.getMaKho());
                tonKho.setMaSanPham(chiTiet.getMaSanPham());
                tonKho.setMaLoHang(chiTiet.getMaLoHang());
                tonKho.setSoLuong(BigDecimal.ZERO);
            }

            BigDecimal tonMoi = tonKho.getSoLuong()
                    .add(chiTiet.getSoLuong());

            tonKho.setSoLuong(tonMoi);

            tonKhoRepository.save(tonKho);

            BienDongTonKho bienDong = new BienDongTonKho();

            bienDong.setMaKho(phieu.getMaKho());
            bienDong.setMaSanPham(chiTiet.getMaSanPham());
            bienDong.setMaLoHang(chiTiet.getMaLoHang());
            bienDong.setLoaiBienDong("NHAP");
            bienDong.setSoLuongThayDoi(chiTiet.getSoLuong());
            bienDong.setTonSau(tonMoi);
            bienDong.setLoaiChungTu("PHIEU_NHAP");
            bienDong.setMaChungTu(String.valueOf(maPhieuNhap));

            bienDongTonKhoRepository.save(bienDong);
        }

        phieu.setTrangThai("DA_XAC_NHAN");
        phieuNhapRepository.save(phieu);
    }

    // Từ chối phiếu nhập
    @Transactional
    public void tuChoiPhieuNhap(Long maPhieuNhap) {

        PhieuNhap phieu = phieuNhapRepository.findById(maPhieuNhap)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu nhập không tồn tại!"));

        if (!"NHAP".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được từ chối phiếu đang chờ duyệt!");
        }

        // Không cập nhật tồn kho khi từ chối
        phieu.setTrangThai("HUY");

        phieuNhapRepository.save(phieu);
    }
}
